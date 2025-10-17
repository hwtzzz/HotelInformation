package com.hotelinformation.controller;


import com.hotelinformation.entity.Region;
import com.hotelinformation.service.RegionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author ${author}
 * @since 2025-03-21
 */
@RestController
@RequestMapping("/region")
public class RegionController {

    @Autowired
    RegionService regionService;

    @GetMapping("/getRegionList")
    public List<Region> getRegionList(){
        return regionService.getRegionList();
    }

    @GetMapping("/addRegion/{name}")
    public List<Region> addRegion(@PathVariable String name){
        return regionService.addRegion(name);
    }

    @GetMapping("/deleteRegion/{regionId}")
    public List<Region> deleteRegion(@PathVariable Integer regionId){
        return regionService.deleteRegion(regionId);
    }

    @GetMapping("/searchRegion/{name}")
    public List<Region> searchRegion(@PathVariable String name){
        return regionService.searchRegion(name);
    }

}

