package com.familytree.domain;

/**
 * PARENT: person1 is the parent, person2 is the child.
 * MARRIAGE: union between two persons (supports multiple marriages, divorce via active/endDate).
 * SIBLING: fratrie explicite (même arbre) ; l’ordre des deux personnes n’a pas d’importance.
 *          On peut aussi modéliser des frères/sœurs uniquement via des liens PARENT partagés.
 */
public enum RelationshipType {
    PARENT,
    MARRIAGE,
    SIBLING
}
