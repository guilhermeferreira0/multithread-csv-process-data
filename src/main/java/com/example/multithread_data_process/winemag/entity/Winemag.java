package com.example.multithread_data_process.winemag.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "wine_reviews")
public class Winemag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "csv_id")
    private String csvId;

    @Column(length = 255)
    private String country;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 255)
    private String designation;

    @Column
    private Integer points;

    @Column
    private Double price;

    @Column(length = 100)
    private String province;

    @Column(name = "region_1", length = 100)
    private String region1;

    @Column(name = "region_2", length = 100)
    private String region2;

    @Column(name = "taster_name", length = 100)
    private String tasterName;

    @Column(name = "taster_twitter_handle", length = 100)
    private String tasterTwitterHandle;

    @Column(length = 500)
    private String title;

    @Column(length = 100)
    private String variety;

    @Column(length = 255)
    private String winery;

    // Getters e Setters (ou use Lombok com @Data)

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCsvId() {
        return csvId;
    }

    public void setCsvId(String csvId) {
        this.csvId = csvId;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getRegion1() {
        return region1;
    }

    public void setRegion1(String region1) {
        this.region1 = region1;
    }

    public String getRegion2() {
        return region2;
    }

    public void setRegion2(String region2) {
        this.region2 = region2;
    }

    public String getTasterName() {
        return tasterName;
    }

    public void setTasterName(String tasterName) {
        this.tasterName = tasterName;
    }

    public String getTasterTwitterHandle() {
        return tasterTwitterHandle;
    }

    public void setTasterTwitterHandle(String tasterTwitterHandle) {
        this.tasterTwitterHandle = tasterTwitterHandle;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getVariety() {
        return variety;
    }

    public void setVariety(String variety) {
        this.variety = variety;
    }

    public String getWinery() {
        return winery;
    }

    public void setWinery(String winery) {
        this.winery = winery;
    }
}
