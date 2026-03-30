package com.familytree.service;

import com.familytree.domain.FamilyTree;
import com.familytree.domain.TreeAccess;
import com.familytree.domain.TreePermission;
import com.familytree.domain.User;
import com.familytree.exception.ForbiddenException;
import com.familytree.repository.TreeAccessRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AccessControlService {

    private final TreeAccessRepository treeAccessRepository;

    public AccessControlService(TreeAccessRepository treeAccessRepository) {
        this.treeAccessRepository = treeAccessRepository;
    }

    @Transactional(readOnly = true)
    public boolean canViewTree(User user, FamilyTree tree) {
        if (tree.isPublic()) {
            return true;
        }
        if (tree.getOwner().getId().equals(user.getId())) {
            return true;
        }
        Optional<TreeAccess> access = treeAccessRepository.findByTreeIdAndUserId(tree.getId(), user.getId());
        return access.isPresent();
    }

    @Transactional(readOnly = true)
    public boolean canEditTree(User user, FamilyTree tree) {
        if (tree.getOwner().getId().equals(user.getId())) {
            return true;
        }
        return treeAccessRepository.findByTreeIdAndUserId(tree.getId(), user.getId())
                .map(a -> a.getPermission() == TreePermission.EDIT)
                .orElse(false);
    }

    public void requireView(User user, FamilyTree tree) {
        if (!canViewTree(user, tree)) {
            throw new ForbiddenException("You cannot view this tree");
        }
    }

    public void requireEdit(User user, FamilyTree tree) {
        if (!canEditTree(user, tree)) {
            throw new ForbiddenException("You cannot modify this tree");
        }
    }
}
