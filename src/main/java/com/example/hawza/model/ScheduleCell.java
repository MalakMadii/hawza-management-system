package com.example.hawza.model;

import jakarta.persistence.*;

@Entity
public class ScheduleCell {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String dayOfWeek;

    @ManyToOne
    @JoinColumn(name = "schedule_row_id")
    private ScheduleRow scheduleRow;

    @ManyToOne
    @JoinColumn(name = "schedule_period_id")
    private SchedulePeriod period;

    // getters and setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public ScheduleRow getScheduleRow() { return scheduleRow; }
    public void setScheduleRow(ScheduleRow scheduleRow) { this.scheduleRow = scheduleRow; }

    public SchedulePeriod getPeriod() { return period; }
    public void setPeriod(SchedulePeriod period) { this.period = period; }
}
