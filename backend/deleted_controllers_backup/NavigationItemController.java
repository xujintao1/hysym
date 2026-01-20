package com.mallmember.controller;

import com.mallmember.entity.NavigationItem;
import com.mallmember.service.INavigationItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/navigation-items")
@CrossOrigin
public class NavigationItemController {

    @Autowired
    private INavigationItemService navigationItemService;

    @GetMapping("/list")
    public Map<String, Object> list() {
        List<NavigationItem> items = navigationItemService.listAllItems();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", items);
        return result;
    }

    @GetMapping("/active")
    public Map<String, Object> getActiveItems() {
        List<NavigationItem> items = navigationItemService.listActiveItems();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", items);
        return result;
    }

    @GetMapping(value = "/{id:\\d+}")  // 限制id只能是数字
    public Map<String, Object> getById(@PathVariable Long id) {
        NavigationItem item = navigationItemService.getById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", item);
        return result;
    }

    @PostMapping
    public Map<String, Object> add(@RequestBody NavigationItem item) {
        boolean success = navigationItemService.save(item);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "添加成功" : "添加失败");
        result.put("data", success);
        return result;
    }

    @PutMapping
    public Map<String, Object> update(@RequestBody NavigationItem item) {
        boolean success = navigationItemService.updateById(item);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "更新成功" : "更新失败");
        result.put("data", success);
        return result;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        boolean success = navigationItemService.removeById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "删除成功" : "删除失败");
        result.put("data", success);
        return result;
    }
}
