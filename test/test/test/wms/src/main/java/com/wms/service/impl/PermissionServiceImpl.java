package com.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.entity.Permission;
import com.wms.mapper.PermissionMapper;
import com.wms.service.PermissionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    @Override
    public List<Permission> listTree() {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Permission::getSort);
        List<Permission> all = this.list(wrapper);
        List<Permission> roots = all.stream()
                .filter(p -> p.getParentId() == null || p.getParentId() == 0)
                .collect(Collectors.toList());
        for (Permission root : roots) {
            setChildren(root, all);
        }
        return roots;
    }

    private void setChildren(Permission parent, List<Permission> all) {
        List<Permission> children = all.stream()
                .filter(p -> parent.getId().equals(p.getParentId()))
                .collect(Collectors.toList());
        if (!children.isEmpty()) {
            for (Permission child : children) {
                setChildren(child, all);
            }
            parent.setChildren(children);
        }
    }
}
