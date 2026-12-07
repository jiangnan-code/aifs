package org.dromara.followup.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.enums.UserType;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.dromara.followup.service.IFuRefService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 引用名称批量解析（仅返回 ID 与名称，供列表外键列展示）
 *
 * @author followup
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/followup/ref")
public class FuRefController extends BaseController {

    private final IFuRefService refService;

    /**
     * 批量解析名称
     */
    @SaCheckLogin
    @GetMapping("/names")
    public R<Map<String, String>> names(@RequestParam String type, @RequestParam List<Long> ids) {
        // 仅后台（PC）账号可用，小程序医生/患者账号不开放
        if (LoginHelper.getUserType() != UserType.SYS_USER) {
            return R.fail("无权访问");
        }
        return R.ok(refService.names(type, ids));
    }
}
