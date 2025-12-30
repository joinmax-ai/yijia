package com.yijia.shopping.controller.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.h5.RegionDao;
import com.yijia.shopping.entity.h5.mysql.Region;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 地区信息控制器 (公开接口，无需登录)
 */
@RestController
@RequestMapping("/h5/region")
@RequiredArgsConstructor
@Tag(name = "H5-地区信息", description = "地区信息相关接口")
public class RegionController {

    private final RegionDao regionDao;

    @GetMapping("/provinces")
    @Operation(summary = "获取所有省份")
    public Result<List<Region>> getProvinces() {
        List<Region> provinces = regionDao.selectList(
            new LambdaQueryWrapper<Region>()
                .eq(Region::getLevel, 1)
                .orderByAsc(Region::getCode));
        return Result.success(provinces);
    }

    @GetMapping("/cities/{provinceCode}")
    @Operation(summary = "根据省份代码获取城市列表")
    public Result<List<Region>> getCities(@PathVariable String provinceCode) {
        List<Region> cities = regionDao.selectList(
            new LambdaQueryWrapper<Region>()
                .eq(Region::getParentCode, provinceCode)
                .eq(Region::getLevel, 2)
                .orderByAsc(Region::getCode));
        return Result.success(cities);
    }

    @GetMapping("/districts/{cityCode}")
    @Operation(summary = "根据城市代码获取区县列表")
    public Result<List<Region>> getDistricts(@PathVariable String cityCode) {
        List<Region> districts = regionDao.selectList(
            new LambdaQueryWrapper<Region>()
                .eq(Region::getParentCode, cityCode)
                .eq(Region::getLevel, 3)
                .orderByAsc(Region::getCode));
        return Result.success(districts);
    }

    @GetMapping("/tree")
    @Operation(summary = "获取完整地区树结构 (用于级联选择器)")
    public Result<List<RegionTree>> getRegionTree() {
        // 获取所有省份
        List<Region> provinces = regionDao.selectList(
            new LambdaQueryWrapper<Region>()
                .eq(Region::getLevel, 1)
                .orderByAsc(Region::getCode));
        
        List<RegionTree> tree = new ArrayList<>();
        
        for (Region province : provinces) {
            RegionTree provinceNode = new RegionTree(province.getCode(), province.getName());
            
            // 获取该省下的城市
            List<Region> cities = regionDao.selectList(
                new LambdaQueryWrapper<Region>()
                    .eq(Region::getParentCode, province.getCode())
                    .eq(Region::getLevel, 2)
                    .orderByAsc(Region::getCode));
            
            if (!cities.isEmpty()) {
                List<RegionTree> cityNodes = new ArrayList<>();
                for (Region city : cities) {
                    RegionTree cityNode = new RegionTree(city.getCode(), city.getName());
                    
                    // 获取该市下的区县
                    List<Region> districts = regionDao.selectList(
                        new LambdaQueryWrapper<Region>()
                            .eq(Region::getParentCode, city.getCode())
                            .eq(Region::getLevel, 3)
                            .orderByAsc(Region::getCode));
                    
                    // 只有有区县时才设置children，否则保持null (antd-mobile Cascader要求)
                    if (!districts.isEmpty()) {
                        List<RegionTree> districtNodes = new ArrayList<>();
                        for (Region district : districts) {
                            districtNodes.add(new RegionTree(district.getCode(), district.getName()));
                        }
                        cityNode.children = districtNodes;
                    }
                    cityNodes.add(cityNode);
                }
                provinceNode.children = cityNodes;
            }
            tree.add(provinceNode);
        }
        
        return Result.success(tree);
    }

    /**
     * 地区树节点
     */
    public static class RegionTree {
        public String value;
        public String label;
        public List<RegionTree> children;

        public RegionTree(String value, String label) {
            this.value = value;
            this.label = label;
        }
    }
}
