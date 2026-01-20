package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.dto.NavigationDTO;
import com.mallmember.dto.SortDTO;
import com.mallmember.entity.Navigation;
import com.mallmember.vo.IconVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 导航管理服务接口
 */
public interface NavigationService extends IService<Navigation> {
    
    /**
     * 获取导航列表（按排序）
     */
    List<Navigation> getNavigationList();
    
    /**
     * 创建导航
     */
    Long createNavigation(NavigationDTO dto);
    
    /**
     * 更新导航
     */
    void updateNavigation(Long id, NavigationDTO dto);
    
    /**
     * 删除导航
     */
    void deleteNavigation(Long id);
    
    /**
     * 上传图标
     */
    IconVO uploadIcon(MultipartFile file);
    
    /**
     * 保存排序
     */
    void saveSort(List<SortDTO> sortData);
    
    /**
     * 切换状态
     */
    void toggleStatus(Long id, Integer status);
}
