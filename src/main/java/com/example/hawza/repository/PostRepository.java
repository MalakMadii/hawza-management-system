package com.example.hawza.repository;

import com.example.hawza.model.Class;
import com.example.hawza.model.Course;
import com.example.hawza.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByCourseAndAClass(Course course, Class aClass);

}