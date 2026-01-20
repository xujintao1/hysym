package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.dto.NavigationDTO;
import com.mallmember.dto.SortDTO;
import com.mallmember.entity.Navigation;
import com.mallmember.entity.NavigationIcon;
import com.mallmember.mapper.NavigationIconMapper;
import com.mallmember.mapper.NavigationMapper;
import com.mallmember.service.NavigationService;
import com.mallmember.vo.IconVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 导航管理服务实现
 */
@Service
@RequiredArgsConstructor
public class NavigationServiceImpl extends ServiceImpl<NavigationMapper, Navigation> implements NavigationService {
    
    private final NavigationIconMapper iconMapper;
    
    // 图标上传路径
    private static final String UPLOAD_PATH = "uploads/icons/";
    
    @Override
    public List<Navigation> getNavigationList() {
        LambdaQueryWrapper<Navigation> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Navigation::getSortOrder);
        return list(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createNavigation(NavigationDTO dto) {
        Navigation navigation = new Navigation();
        BeanUtils.copyProperties(dto, navigation);
        save(navigation);
        return navigation.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateNavigation(Long id, NavigationDTO dto) {
        Navigation navigation = getById(id);
        if (navigation == null) {
            throw new RuntimeException("导航不存在");
        }
        BeanUtils.copyProperties(dto, navigation);
        navigation.setId(id);
        updateById(navigation);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNavigation(Long id) {
        removeById(id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public IconVO uploadIcon(MultipartFile file) {
        // 验证文件
        if (file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new RuntimeException("文件名不能为空");
        }
        
        // 验证文件类型
        String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        if (!ext.equals(".svg") && !ext.equals(".png")) {
            throw new RuntimeException("只支持SVG和PNG格式");
        }
        
        // 验证文件大小（最大500KB）
        if (file.getSize() > 500 * 1024) {
            throw new RuntimeException("文件大小不能超过500KB");
        }
        
        try {
            // 生成唯一文件名
            String filename = UUID.randomUUID().toString() + ext;
            
            // 确保上传目录存在
            Path uploadDir = Paths.get(UPLOAD_PATH);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            
            // 保存文件
            Path filePath = uploadDir.resolve(filename);
            file.transferTo(filePath.toFile());
            
            // 保存到图标库
            NavigationIcon icon = new NavigationIcon();
            icon.setName(originalFilename);
            icon.setUrl("/" + UPLOAD_PATH + filename);
            icon.setCategory("custom");
            iconMapper.insert(icon);
            
            // 返回图标信息
            IconVO vo = new IconVO();
            vo.setName(originalFilename);
            vo.setUrl("/" + UPLOAD_PATH + filename);
            vo.setCategory("custom");
            return vo;
            
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSort(List<SortDTO> sortData) {
        for (SortDTO dto : sortData) {
            Navigation navigation = getById(dto.getId());
            if (navigation != null) {
                navigation.setSortOrder(dto.getSortOrder());
                updateById(navigation);
            }
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id, Integer status) {
        Navigation navigation = getById(id);
        if (navigation == null) {
            throw new RuntimeException("导航不存在");
        }
        navigation.setStatus(status);
        updateById(navigation);
    }
}
