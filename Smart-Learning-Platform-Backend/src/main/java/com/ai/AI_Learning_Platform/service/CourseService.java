package com.ai.AI_Learning_Platform.service;

import com.ai.AI_Learning_Platform.model.Course;
import com.ai.AI_Learning_Platform.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;

    // Create a new course
    public Course createCourse(Course course) {
        return courseRepository.save(course);
    }

    // Get all courses
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    // Get course by ID
    public Optional<Course> getCourseById(UUID id) {
        return courseRepository.findById(id);
    }

    // Update a course
    public Course updateCourse(UUID id, Course updatedCourse) {
        return courseRepository.findById(id).map(course -> {
            course.setTitle(updatedCourse.getTitle());
            course.setDescription(updatedCourse.getDescription());
            course.setContent(updatedCourse.getContent());
            course.setLevel(updatedCourse.getLevel());
            return courseRepository.save(course);
        }).orElseThrow(() -> new RuntimeException("Course not found"));
    }

    // Delete a course
    public void deleteCourse(UUID id) {
        courseRepository.deleteById(id);
    }
}