
package com.regpub.clientcapture.service.impl;

import com.regpub.clientcapture.entity.*;
import com.regpub.clientcapture.enums.TaskStatus;
import com.regpub.clientcapture.repository.*;
import com.regpub.clientcapture.service.SubmissionService;
import org.springframework.stereotype.Service;

@Service
public class SubmissionServiceImpl implements SubmissionService{

 private final TaskRepository taskRepo;
 private final ResearchSubmissionRepository subRepo;

 public SubmissionServiceImpl(TaskRepository t,ResearchSubmissionRepository s){
  this.taskRepo=t;
  this.subRepo=s;
 }

 private String generateBusinessKey(Task task){
  return (task.getCountry()+"|"+task.getCondition())
          .toLowerCase().trim();
 }

 public ResearchSubmission submit(Long taskId, ResearchSubmission s){

  Task task=taskRepo.findById(taskId).orElseThrow();

  if(subRepo.existsByTaskId(taskId))
   throw new RuntimeException("Already submitted");

  String key=generateBusinessKey(task);

  if(subRepo.existsByBusinessKey(key))
   throw new RuntimeException("Duplicate business key");

  s.setBusinessKey(key);
  s.setTask(task);

  task.setStatus(TaskStatus.FINISHED);
  taskRepo.save(task);

  return subRepo.save(s);
 }
}
