package com.kfir.inventory_be.models;

import lombok.Data;

@Data
public class Note {

    private String id;
    private String text;
    private String date;
    private String time;
    private String editedDate;
    private String editedTime;

}
