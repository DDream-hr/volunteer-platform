package com.example.volunteerplatform.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;

@Data
public class PageVO<T> {
    private List<T> records;
    private long total;
    private long size;
    private long current;
    private long pages;

    public static <T> PageVO<T> of(IPage<T> page){
        PageVO<T> vo = new PageVO<>();
        vo.setPages(page.getPages());
        vo.setCurrent(page.getCurrent());
        vo.setSize(page.getSize());
        vo.setTotal(page.getTotal());
        vo.setRecords(page.getRecords());
        return vo;
    }
}
