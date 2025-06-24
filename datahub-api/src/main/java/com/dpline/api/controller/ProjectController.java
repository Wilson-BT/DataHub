package com.dpline.api.controller;


import com.dpline.api.config.Result;
import com.dpline.api.service.ProjectService;
import com.dpline.dao.Dto.ProjectDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutionException;

@RequestMapping("/projectManagement")
@RestController
public class ProjectController {

    @Autowired
    ProjectService projectService;

    @GetMapping("/list")
    public Result<Object> listProject(@RequestParam("pageNo") Integer pageNo,
                                    @RequestParam("pageSize") Integer pageSize,
                                    @RequestParam(value = "name",required =  false) String projectName) throws ExecutionException {
        return projectService.listProject(pageNo,pageSize,projectName);
    }

    /**
     * create project
     * @param projectDto
     * @return
     */
    @PostMapping("/create")
    public Result<Object> create(@RequestBody ProjectDto projectDto) {
        return projectService.createProject(projectDto);
    }

    /**
     * update project
     * @param projectDto
     * @return
     */
    @PostMapping("/update")
    public Result<Object> update(@RequestBody ProjectDto projectDto) {
        return projectService.updateProject(projectDto);
    }

    /**
     *
     * delete project
     * @param projectId
     * @return
     */
    @PostMapping("/delete")
    public Result<Object> deleteProject(@RequestParam("projectId") long projectId) {
        return projectService.deleteProject(projectId);
    }

}
