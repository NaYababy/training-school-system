package org.yu.common.translation.core.impl;

import org.yu.common.core.service.DictService;
import org.yu.common.core.utils.StringUtils;
import org.yu.common.translation.annotation.TranslationType;
import org.yu.common.translation.constant.TransConstant;
import org.yu.common.translation.core.TranslationInterface;
import lombok.AllArgsConstructor;

/**
 * 字典翻译实现
 *
 * @author Lion Li
 */
@AllArgsConstructor
@TranslationType(type = TransConstant.DICT_TYPE_TO_LABEL)
public class DictTypeTranslationImpl implements TranslationInterface<String> {

    private final DictService dictService;

    @Override
    public String translation(Object key, String other) {
        if (key instanceof String && StringUtils.isNotBlank(other)) {
            return dictService.getDictLabel(other, key.toString());
        }
        return null;
    }
}
