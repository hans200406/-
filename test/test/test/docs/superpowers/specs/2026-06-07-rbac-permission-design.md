# 权限管理模块完善方案（RBAC）

## 1. 现状分析

### 当前问题
- **User 实体**：`roleId` 是硬编码整数（0=管理员, 1=教师, 2=学生），未关联 Role 表
- **Role 表**：独立存在，与 User 无关联
- **Permission 表**：独立存在，与 Role、Menu 无关联
- **Menu 表**：独立存在，与 Role 无关联
- **前端菜单**：通过硬编码 `v-if="isAdmin"` / `v-if="isTeacher"` 控制可见性
- **路由**：无 `beforeEach` 守卫，无权限校验
- **后端**：无 API 级别的权限拦截

### 改造目标
- 建立 User → Role → Menu 的标准 RBAC 关联链
- 管理员可在角色管理页面为每个角色分配可访问的菜单
- 前端菜单根据用户角色动态渲染
- 仅控制菜单级可见性，不涉及按钮级和 API 级权限

---

## 2. 数据库设计

### 2.1 新建 `role_menu` 关联表
```sql
CREATE TABLE role_menu (
    id INT PRIMARY KEY AUTO_INCREMENT,
    role_id INT NOT NULL COMMENT '角色ID',
    menu_id INT NOT NULL COMMENT '菜单ID',
    INDEX idx_role_id (role_id),
    INDEX idx_menu_id (menu_id)
);
```

### 2.2 User 表（已有，无需改动）
User 实体已有 `roleId` 字段，其值对应 Role 表的 `id`：
- roleId=0 → 管理员
- roleId=1 → 教师
- roleId=2 → 学生

### 2.3 现有表保持不变
- **Role 表**：id, name, code, description, dataScope, status, sort
- **Menu 表**：id, name, code, type, path, sort, isShow, status
- **Permission 表**：保留不动，暂不纳入本次改造

---

## 3. 后端设计

### 3.1 新增实体
- `RoleMenu.java`：关联 role_id 和 menu_id

### 3.2 新增接口
| 接口 | 方法 | 说明 |
|------|------|------|
| `/role/{roleId}/menus` | GET | 获取角色已分配的菜单ID列表 |
| `/role/{roleId}/menus` | POST | 保存角色的菜单分配（接收 menuId 数组） |
| `/menu/tree` | GET | 获取菜单树结构（供角色分配时选择） |
| `/user/menus` | GET | 获取当前登录用户可见的菜单列表 |

### 3.3 修改接口
- **登录接口** `/user/login`：返回结果中增加 `menus` 字段，包含用户角色对应的菜单列表
- **用户管理**：编辑用户时，角色选择从 Role 表动态加载

### 3.4 数据流
```
登录 → 查询用户 roleId → 查询 role_menu → 查询 menu → 返回菜单列表
                                                              ↓
                                                前端存储到 sessionStorage
                                                              ↓
                                                APage.vue 动态渲染菜单
```

---

## 4. 前端设计

### 4.1 APage.vue（侧边栏菜单）
- 移除所有 `v-if="isAdmin"` / `v-if="isTeacher"` 硬编码
- 改为从 `sessionStorage` 读取登录时返回的菜单列表
- 动态渲染 `el-menu`，根据菜单数据的 `path` 和 `name` 生成菜单项
- 保留 `isAdmin` 和 `isTeacher` 计算属性（用于其他非菜单逻辑）

### 4.2 RolePage.vue（角色管理）
- 新增「分配菜单」按钮
- 点击弹出对话框，展示菜单树（从 `/menu/tree` 获取）
- 已分配的菜单默认勾选，管理员可勾选/取消勾选
- 保存调用 `/role/{roleId}/menus` POST 接口

### 4.3 router/index.js
- 增加 `beforeEach` 路由守卫
- 校验用户是否有权限访问目标路由
- 从 sessionStorage 读取菜单列表，检查目标路径是否在菜单 path 中
- 无权限时跳转到首页或提示

### 4.4 UserPage.vue（用户管理）
- 编辑用户时，角色下拉框从 Role 表动态加载（调用 `/role/list`）
- 替换原有的硬编码角色选项

---

## 5. 实施步骤

1. 数据库：创建 `role_menu` 表，初始化默认数据（管理员拥有全部菜单）
2. 后端：创建 RoleMenu 实体 + Service + Controller
3. 后端：修改登录接口，返回菜单列表
4. 后端：新增菜单树接口、角色菜单分配接口
5. 前端：修改登录逻辑，存储菜单数据
6. 前端：重构 APage.vue 动态菜单渲染
7. 前端：重构 RolePage.vue 增加菜单分配功能
8. 前端：修改 UserPage.vue 角色动态加载
9. 前端：增加路由守卫
10. 测试：验证各角色菜单权限是否正确

---

## 6. 默认数据初始化

```sql
-- 管理员(roleId=0)拥有所有菜单
INSERT INTO role_menu (role_id, menu_id)
SELECT 0, id FROM menu;

-- 教师(roleId=1)拥有部分菜单（根据实际需求配置）
-- 学生(roleId=2)拥有基础菜单（根据实际需求配置）
```