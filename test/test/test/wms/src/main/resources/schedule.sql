CREATE TABLE IF NOT EXISTS edu_schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    semester_id BIGINT COMMENT '学期ID',
    week_range VARCHAR(50) COMMENT '教学周范围',
    weekday INT COMMENT '星期(1-7)',
    section_id BIGINT COMMENT '节次ID',
    building_id BIGINT COMMENT '楼宇ID',
    room_id BIGINT COMMENT '房间ID',
    major_id BIGINT COMMENT '专业ID',
    class_id BIGINT COMMENT '班级ID',
    teacher_id BIGINT COMMENT '教师ID',
    course_id BIGINT COMMENT '课程ID',
    schedule_type VARCHAR(50) COMMENT '排课类型(centralized/reservation/teachingApply)',
    status VARCHAR(50) COMMENT '状态',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='排课表';

CREATE INDEX idx_semester_id ON edu_schedule(semester_id);
CREATE INDEX idx_building_id ON edu_schedule(building_id);
CREATE INDEX idx_room_id ON edu_schedule(room_id);
CREATE INDEX idx_class_id ON edu_schedule(class_id);
CREATE INDEX idx_teacher_id ON edu_schedule(teacher_id);
CREATE INDEX idx_course_id ON edu_schedule(course_id);