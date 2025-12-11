package com.example.qlcv.Models;

public class Tag_Item {
    private String tag_id;
    private String tag_name;
    private String tag_notes;
    private String tag_color; // Mã màu hex như #FF6B6B
    
    public Tag_Item() {
    }

    public Tag_Item(String tag_name, String tag_id, String tag_notes) {
        this.tag_name = tag_name;
        this.tag_id = tag_id;
        this.tag_notes = tag_notes;
    }

    public String getTag_id() {
        return tag_id;
    }

    public void setTag_id(String tag_id) {
        this.tag_id = tag_id;
    }

    public String getTag_name() {
        return tag_name;
    }

    public void setTag_name(String tag_name) {
        this.tag_name = tag_name;
    }


    public String getTag_notes() {
        return tag_notes;
    }

    public Tag_Item getTag_item() {
        return this;
    }

    public void setTag_notes(String tag_notes) {
        this.tag_notes = tag_notes;
    }

    public String getTag_color() {
        return tag_color;
    }

    public void setTag_color(String tag_color) {
        this.tag_color = tag_color;
    }

    @Override
    public String toString() {
        return "Tag_Item{" +
                "tag_id='" + tag_id + '\'' +
                ", tag_name='" + tag_name + '\'' +
                ", tag_color='" + tag_color + '\'' +
                '}';
    }
}
