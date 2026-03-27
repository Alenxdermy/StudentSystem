package com.example.studentmanager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.studentmanager.entity.Student;

public interface StudentService extends IService<Student> {
    Page<Student> findPage(Integer pageNum, Integer pageSize, String query);
}
