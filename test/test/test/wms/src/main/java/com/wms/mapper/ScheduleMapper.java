package com.wms.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.entity.Schedule;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface ScheduleMapper extends com.baomidou.mybatisplus.core.mapper.BaseMapper<Schedule> {

    @Select("<script>" +
            "SELECT s.*, " +
            "sem.semester_name as semesterName, " +
            "b.building_name as buildingName, " +
            "r.room_name as roomName, " +
            "r.room_number as roomNumber, " +
            "m.name as majorName, " +
            "c.name as className, " +
            "u.name as teacherName, " +
            "co.course_name as courseName, " +
            "sec.name as sectionName " +
            "FROM edu_schedule s " +
            "LEFT JOIN semester sem ON s.semester_id = sem.id " +
            "LEFT JOIN building b ON s.building_id = b.id " +
            "LEFT JOIN room r ON s.room_id = r.id " +
            "LEFT JOIN major m ON s.major_id = m.id " +
            "LEFT JOIN class c ON s.class_id = c.id " +
            "LEFT JOIN user u ON s.teacher_id = u.id " +
            "LEFT JOIN course co ON s.course_id = co.id " +
            "LEFT JOIN section sec ON s.section_id = sec.id " +
            "<where>" +
            "<if test=\"semesterId != null\"> AND s.semester_id = #{semesterId} </if>" +
            "<if test=\"weekRange != null and weekRange != ''\"> AND s.week_range LIKE CONCAT('%', #{weekRange}, '%') </if>" +
            "<if test=\"buildingId != null\"> AND s.building_id = #{buildingId} </if>" +
            "<if test=\"roomId != null\"> AND s.room_id = #{roomId} </if>" +
            "<if test=\"majorId != null\"> AND s.major_id = #{majorId} </if>" +
            "<if test=\"classId != null\"> AND s.class_id = #{classId} </if>" +
            "<if test=\"teacherId != null\"> AND s.teacher_id = #{teacherId} </if>" +
            "<if test=\"teacherIds != null and teacherIds.size() > 0\"> AND s.teacher_id IN <foreach collection=\"teacherIds\" item=\"id\" open=\"(\" separator=\",\" close=\")\">#{id}</foreach> </if>" +
            "<if test=\"courseId != null\"> AND s.course_id = #{courseId} </if>" +
            "<if test=\"scheduleType != null and scheduleType != ''\">" +
            "<choose>" +
            "<when test=\"scheduleType == 'centralized'\"> AND s.schedule_type IN ('centralized', 'experiment') </when>" +
            "<otherwise> AND s.schedule_type = #{scheduleType} </otherwise>" +
            "</choose>" +
            "</if>" +
            "<if test=\"weekday != null\"> AND s.weekday = #{weekday} </if>" +
            "<if test=\"sectionId != null\"> AND s.section_id = #{sectionId} </if>" +
            "</where>" +
            "ORDER BY s.weekday ASC, s.section_id ASC" +
            "</script>")
    IPage<Schedule> selectSchedulePage(Page<Schedule> page, 
            @Param("semesterId") Long semesterId,
            @Param("weekRange") String weekRange,
            @Param("buildingId") Long buildingId,
            @Param("roomId") Long roomId,
            @Param("majorId") Long majorId,
            @Param("classId") Long classId,
            @Param("teacherId") Long teacherId,
            @Param("teacherIds") List<Integer> teacherIds,
            @Param("courseId") Long courseId,
            @Param("scheduleType") String scheduleType,
            @Param("weekday") Integer weekday,
            @Param("sectionId") Long sectionId);
}