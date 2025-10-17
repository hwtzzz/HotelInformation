package com.hotelinformation.controller;


import com.hotelinformation.entity.Serve;
import com.hotelinformation.service.ServeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author ${author}
 * @since 2025-03-21
 */
@RestController
@RequestMapping("/service")
public class ServeController {

    @Autowired
    ServeService serveService;

    @GetMapping("/getServiceList/{hotelId}")
    public List<Serve> getServiceList(@PathVariable Integer hotelId) {
        return serveService.getServiceList(hotelId);
    }

    @PostMapping("/addService")
    public List<Serve> addService(@RequestBody Serve serve) {
        return serveService.addService(serve);
    }

    @GetMapping("/deleteService/{serviceId}")
    public List<Serve> deleteService(@PathVariable Integer serviceId) {
        return serveService.deleteService(serviceId);
    }

    @PostMapping("/updateService")
    public List<Serve> updateService(@RequestBody Serve serve) {
        return serveService.updateService(serve);
    }

}

