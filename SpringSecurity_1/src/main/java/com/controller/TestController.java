package com.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.model.Student;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class TestController {
	
	List<Student> students=new ArrayList<>(List.of(
			new Student(1,"jack",19),
			new Student(2,"tom",20),
			new Student(3,"mike",22)));
	
	@RequestMapping("/")
	public String hello(HttpServletRequest request) {
		return "welcome to spring " + request.getSession().getId();
	}
	
	@GetMapping("/getAll")
	public List<Student> getAllStudents() {
		return students;
	}
	
	@PostMapping("/save")
	public Student saveStudent(@RequestBody Student st) {
		students.add(st);
		for(Student it: students) {
			System.out.println(it);
		}
		return st;
	}
	
	@GetMapping("/csrf")
	public CsrfToken getToken(HttpServletRequest request) {
		return (CsrfToken) request.getAttribute("_csrf");
	}
}
