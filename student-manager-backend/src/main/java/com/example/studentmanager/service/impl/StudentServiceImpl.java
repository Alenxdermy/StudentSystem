package com.example.studentmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.studentmanager.entity.Student;
import com.example.studentmanager.mapper.StudentMapper;
import com.example.studentmanager.service.StudentService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    @Override
    public Page<Student> findPage(Integer pageNum, Integer pageSize, String query) {
        Page<Student> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query)) {
            wrapper.like(Student::getName, query).or().like(Student::getStudentId, query);
        }
        wrapper.orderByDesc(Student::getId);
        return this.page(page, wrapper);
    }
}
