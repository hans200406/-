package com.wms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wms.entity.Permission;

import java.util.List;

public interface PermissionService extends IService<Permission> {
    List<Permission> listTree();
}
