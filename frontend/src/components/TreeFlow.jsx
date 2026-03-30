import { memo, useEffect } from 'react';
import {
  Background,
  Controls,
  Handle,
  MiniMap,
  Position,
  ReactFlow,
  useEdgesState,
  useNodesState,
} from '@xyflow/react';
import '@xyflow/react/dist/style.css';

const PersonCardNode = memo(function PersonCardNode({ data }) {
  const genderClass = data.gender === 'FEMALE' ? 'ft-person-card-female' : 'ft-person-card-male';
  return (
    <div className={`ft-person-card-node ${genderClass}`}>
      <Handle type="target" position={Position.Top} />
      <div className="ft-person-card-head">
        <div className="ft-person-card-avatar-wrap">
          {data.imageUrl ? (
            <img src={data.imageUrl} alt={data.title} className="ft-person-card-avatar" />
          ) : (
            <div className="ft-person-card-avatar-fallback">{(data.title || '?').slice(0, 1).toUpperCase()}</div>
          )}
        </div>
      </div>
      <div className="ft-person-card-name">
        {data.title}
        {!data.alive && <span className="ft-person-card-deceased"> · †</span>}
      </div>
      {data.commercialId && <div className="ft-person-card-id">{data.commercialId}</div>}
      <Handle type="source" position={Position.Bottom} />
    </div>
  );
});

const nodeTypes = { personCard: PersonCardNode };

function computeDepths(persons, relationships) {
  const parentsOf = new Map();
  relationships
    .filter((r) => r.type === 'PARENT')
    .forEach((r) => {
      const list = parentsOf.get(r.person2Id) ?? [];
      list.push(r.person1Id);
      parentsOf.set(r.person2Id, list);
    });

  const memo = new Map();
  const visiting = new Set();

  function depth(id) {
    if (memo.has(id)) {
      return memo.get(id);
    }
    if (visiting.has(id)) {
      return 0;
    }
    visiting.add(id);
    const ps = parentsOf.get(id) ?? [];
    let d = 0;
    if (ps.length > 0) {
      d = Math.max(...ps.map(depth)) + 1;
    }
    visiting.delete(id);
    memo.set(id, d);
    return d;
  }

  persons.forEach((p) => depth(p.id));
  return memo;
}

function buildElements(persons, relationships) {
  const depths = computeDepths(persons, relationships);
  const byDepth = new Map();
  persons.forEach((p) => {
    const d = depths.get(p.id) ?? 0;
    if (!byDepth.has(d)) {
      byDepth.set(d, []);
    }
    byDepth.get(d).push(p);
  });

  const nodes = [];
  byDepth.forEach((list, d) => {
    list.sort((a, b) => `${a.lastName} ${a.firstName}`.localeCompare(`${b.lastName} ${b.firstName}`));
    const spread = Math.max((list.length - 1) * 220, 0);
    list.forEach((p, i) => {
      const title = p.usualName || `${p.firstName} ${p.lastName}`;
      nodes.push({
        id: p.id,
        position: { x: i * 220 - spread / 2, y: d * 170 },
        type: 'personCard',
        data: {
          title,
          alive: p.alive,
          gender: p.gender,
          commercialId: p.commercialId,
          imageUrl: p.imageUrl,
        },
      });
    });
  });

  const edges = relationships.map((r) => {
    const isMarriage = r.type === 'MARRIAGE';
    const isSibling = r.type === 'SIBLING';
    const label = isMarriage ? 'marriage' : isSibling ? 'sibling' : 'parent';
    const stroke = isMarriage ? '#a855f7' : isSibling ? '#0d9488' : '#94a3b8';
    return {
      id: `${r.type}-${r.id}`,
      source: r.person1Id,
      target: r.person2Id,
      label,
      animated: r.type === 'PARENT',
      style: { stroke },
    };
  });

  return { nodes, edges };
}

export default function TreeFlow({ detail, onSelectPerson }) {
  const [nodes, setNodes, onNodesChange] = useNodesState([]);
  const [edges, setEdges, onEdgesChange] = useEdgesState([]);

  useEffect(() => {
    const built = buildElements(detail.persons ?? [], detail.relationships ?? []);
    setNodes(built.nodes);
    setEdges(built.edges);
  }, [detail, setNodes, setEdges]);

  return (
    <div className="ft-tree-wrap">
      <ReactFlow
        nodes={nodes}
        edges={edges}
        nodeTypes={nodeTypes}
        onNodesChange={onNodesChange}
        onEdgesChange={onEdgesChange}
        fitView
        minZoom={0.2}
        proOptions={{ hideAttribution: true }}
        onNodeClick={(_, node) => {
          const person = (detail.persons ?? []).find((p) => p.id === node.id);
          if (person) {
            onSelectPerson(person);
          }
        }}
      >
        <Background gap={16} />
        <MiniMap pannable zoomable />
        <Controls />
      </ReactFlow>
    </div>
  );
}
