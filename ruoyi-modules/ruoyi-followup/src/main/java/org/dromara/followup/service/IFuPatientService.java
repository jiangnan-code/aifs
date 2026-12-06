package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuPatientBo;
import org.dromara.followup.domain.vo.FuPatientVo;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.dromara.followup.domain.FuPatient;
import org.dromara.followup.domain.FuPatientDoctor;

/**
 * 患者Service接口
 *
 * @author followup
 */
public interface IFuPatientService {

    /**
     * 查询患者
     *
     * @param id 主键
     * @return 患者
     */
    FuPatientVo queryById(Long id);

    /**
     * 分页查询患者列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 患者分页列表
     */
    PageResult<FuPatientVo> queryPageList(FuPatientBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的患者列表
     *
     * @param bo 查询条件
     * @return 患者列表
     */
    List<FuPatientVo> queryList(FuPatientBo bo);

    /**
     * 新增患者
     *
     * @param bo 患者
     * @return 是否新增成功
     */
    Boolean insertByBo(FuPatientBo bo);

    /**
     * 修改患者
     *
     * @param bo 患者
     * @return 是否修改成功
     */
    Boolean updateByBo(FuPatientBo bo);

    /**
     * 校验并批量删除患者信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 按身份证号、或姓名+手机号查找平台已有患者
     */
    FuPatient findExisting(String idCard, String name, String phone);

    /**
     * 根据身高体重计算 BMI
     */
    void computeBmi(FuPatient patient);

    /**
     * 绑定患者与医生（已存在则恢复绑定）
     *
     * @param patientId    患者ID
     * @param doctorUserId 医生用户ID
     * @param projectId    项目ID
     * @param source       来源
     * @return 绑定关系
     */
    FuPatientDoctor bind(Long patientId, Long doctorUserId, Long projectId, String source);

    /**
     * 患者列表多标签数量：all全部 month本月新增 unassigned待分配
     */
    Map<String, Long> tabCount();
}
