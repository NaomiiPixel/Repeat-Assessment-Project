/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package org.openjfx._24279587_server;

public class Lecture {
    private String day;
    private String time;
    private String room;
    private String module;

    public Lecture(String day, String time, String room, String module) {
        this.day = day;
        this.time = time;
        this.room = room;
        this.module = module;
    }

    public String getDay() {
        return day;
    }

    public String getTime() {
        return time;
    }
    
    public void setTime(String time) {

    this.time = time;

}

    public String getRoom() {
        return room;
    }

    public String getModule() {
        return module;
    }

    @Override
    public String toString() {
        return day + " " + time + " | Room: " + room + " | Module: " + module;
    }
}
