package com.ft.common.core.pojo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class PageBean implements Serializable {

    private Integer count;

    private List<?> list;

    public PageBean() {}

    public PageBean(Integer count, List<?> list) {
        this.count = count;
        this.list = list;
    }
}