package com.hotelinformation.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotelinformation.dto.ChartsInfo;
import com.hotelinformation.entity.Worker;
import com.hotelinformation.service.WorkerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author ${author}
 * @since 2025-03-14
 */
@RestController
@RequestMapping("/worker")
public class WorkerController {


    @Autowired
    WorkerService workerService;

    /**
     * 管理员登录
     *
     * @param username
     * @param password
     * @return
     */
    @GetMapping("/login/{username}/{password}")
    public Worker login(@PathVariable String username, @PathVariable String password) {
        return workerService.login(username, password);
    }

    /**
     * 获取所有管理员分页
     *
     * @param currentPage
     * @param pageSize
     * @return
     */
    @GetMapping("/getWorkerList/{currentPage}/{pageSize}")
    public Page<Worker> getWorkerList(@PathVariable Integer currentPage, @PathVariable Integer pageSize) {
        return workerService.getWorkerList(currentPage, pageSize);
    }

    /**
     * 修改管理员信息
     *
     * @param worker
     */
    @PostMapping("/updateWorker")
    public void updateWorker(@RequestBody Worker worker) {
        workerService.updateWorker(worker);
    }

    /**
     * 添加管理员
     *
     * @param worker
     * @return
     */
    @PostMapping("/addWorker")
    public Page<Worker> addTeacher(@RequestBody Worker worker) {
        return workerService.addWorker(worker);
    }

    /**
     * 删除管理员信息
     *
     * @param workerId
     * @return
     */
    @GetMapping("/deleteWorker/{workerId}")
    public Page<Worker> deleteWorker(@PathVariable Integer workerId) {
        return workerService.deleteWorker(workerId);
    }

    /**
     * 查找管理员
     *
     * @param worker
     * @return
     */
    @PostMapping("/searchWorker")
    public List<Worker> searchWorker(@RequestBody Worker worker) {
        return workerService.searchWorker(worker.getName(), worker.getHotelId());
    }

    /**
     * 修改管理员密码
     *
     * @param workerId
     * @return
     */
    @GetMapping("/resetPassword/{workerId}")
    public Page<Worker> resetPassword(@PathVariable Integer workerId) {
        return workerService.resetPassword(workerId);
    }

    @GetMapping("/getHotelWorkerList/{currentPage}/{pageSize}/{hotelId}")
    public Page<Worker> getHotelWorkerList(@PathVariable Integer currentPage,
                                           @PathVariable Integer pageSize,
                                           @PathVariable Integer hotelId) {
        return workerService.getHotelWorkerList(currentPage, pageSize, hotelId);
    }

    @GetMapping("/getDataInfo/{hotelId}")
    public ChartsInfo getDataInfo(@PathVariable Integer hotelId) {
        return workerService.getDataInfo(hotelId);
    }

}

