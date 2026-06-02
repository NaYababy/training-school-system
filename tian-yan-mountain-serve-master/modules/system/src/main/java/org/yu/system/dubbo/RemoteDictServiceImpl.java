package org.yu.system.dubbo;

import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.yu.common.core.utils.MapstructUtils;
import org.yu.system.api.RemoteDictService;
import org.yu.system.api.domain.vo.RemoteDictDataVo;
import org.yu.system.api.domain.vo.RemoteDictTypeVo;
import org.yu.system.domain.vo.SysDictDataVo;
import org.yu.system.domain.vo.SysDictTypeVo;
import org.yu.system.service.ISysDictTypeService;
import org.springframework.stereotype.Service;
import org.yu.system.domain.convert.SysDictDataVoConvert;
import org.yu.system.domain.convert.SysDictTypeVoConvert;

import java.util.List;

/**
 * 字典服务
 *
 * @author Lion Li
 */
@RequiredArgsConstructor
@Service
@DubboService
public class RemoteDictServiceImpl implements RemoteDictService {

    private final ISysDictTypeService sysDictTypeService;

    /**
     * remote根据字典类型查询字典
     *
     * @param dictType 字典类型
     * @return RemoteDictTypeVo
     * @see SysDictTypeVoConvert
     */
    @Override
    public RemoteDictTypeVo selectDictTypeByType(String dictType) {
        SysDictTypeVo vo = sysDictTypeService.selectDictTypeByType(dictType);
        return MapstructUtils.convert(vo, RemoteDictTypeVo.class);
    }

    /**
     * remote根据字典类型查询字典数据
     *
     * @param dictType 字典类型
     * @return 字典数据集合信息
     * @see SysDictDataVoConvert
     */
    @Override
    public List<RemoteDictDataVo> selectDictDataByType(String dictType) {
        List<SysDictDataVo> list = sysDictTypeService.selectDictDataByType(dictType);
        return MapstructUtils.convert(list, RemoteDictDataVo.class);
    }

}
