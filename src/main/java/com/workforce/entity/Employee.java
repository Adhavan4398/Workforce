package com.workforce.entity;

import jakarta.persistence.*;
import java.util.Set;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(
			name = "employee_skill", 
			joinColumns = @JoinColumn(name = "employee_id"), 
			inverseJoinColumns = @JoinColumn(name = "skill_id")
		)
	private Set<Skill> skills;

    @Column(nullable = false)
    private Integer maxHoursPerWeek;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<Skill> getSkills() {
        return skills;
    }

    public void setSkills(Set<Skill> skills) {
        this.skills = skills;
    }

    public Integer getMaxHoursPerWeek() {
        return maxHoursPerWeek;
    }

    public void setMaxHoursPerWeek(Integer maxHoursPerWeek) {
        this.maxHoursPerWeek = maxHoursPerWeek;
    }
}
