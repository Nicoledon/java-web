package com.university.grade.service;

import com.university.grade.entity.*;
import com.university.grade.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BaseDataService {

    @Autowired private DepartmentRepository depRepo;
    @Autowired private MajorRepository majorRepo;
    @Autowired private SchoolClassRepository classRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private SemesterRepository semRepo;

    public List<Department> listDepartments() { return depRepo.findAll(); }
    public List<Major> listMajors() { fillMajorExtra(majorRepo.findAll()); return majorRepo.findAll(); }
    public List<Major> majorsByDept(Long depId) { return majorRepo.findByDepartmentId(depId); }
    public List<SchoolClass> listClasses() { return classRepo.findAll(); }
    public List<SchoolClass> classesByMajor(Long mid) { return classRepo.findByMajorId(mid); }
    public List<Course> listCourses() { return courseRepo.findAll(); }
    public List<Semester> listSemesters() { return semRepo.findAll(); }
    public Semester currentSemester() { return semRepo.findFirstByIsCurrentOrderByIdDesc(1).orElse(null); }

    public Department saveDept(Department d) { return depRepo.save(d); }
    public void delDept(Long id) { depRepo.deleteById(id); }
    public Major saveMajor(Major m) { return majorRepo.save(m); }
    public void delMajor(Long id) { majorRepo.deleteById(id); }
    public SchoolClass saveClass(SchoolClass c) { return classRepo.save(c); }
    public void delClass(Long id) { classRepo.deleteById(id); }
    public Course saveCourse(Course c) { return courseRepo.save(c); }
    public void delCourse(Long id) { courseRepo.deleteById(id); }
    public Semester saveSemester(Semester s) { return semRepo.save(s); }
    public void delSemester(Long id) { semRepo.deleteById(id); }

    @Transactional
    public void setCurrentSemester(Long id) {
        semRepo.findAll().forEach(s -> s.setIsCurrent(0));
        semRepo.flush();
        semRepo.findById(id).ifPresent(s -> { s.setIsCurrent(1); semRepo.save(s); });
    }

    private void fillMajorExtra(List<Major> list) {
        // placeholder for future enrichment
    }
}