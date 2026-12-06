package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuPatientDoctorBo;
import org.dromara.followup.domain.vo.FuPatientDoctorVo;

import java.util.Collection;
import java.util.List;

/**
 * 患者医生绑定Service接口
 *
 * @author followup
 */
public interface IFuPatientDoctorService {

    /**
     * 查询患者医生绑定
     *
     * @param id 主键
     * @return 患者医生绑定
     */
    FuPatientDoctorVo queryById(Long id);

    /**
     * 分页查询患者医生绑定列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 患者医生绑定分页列表
     */
    PageResult<FuPatientDoctorVo> queryPageList(FuPatientDoctorBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的患者医生绑定列表
     *
     * @param bo 查询条件
     * @return 患者医生绑定列表
     */
    List<FuPatientDoctorVo> queryList(FuPatientDoctorBo bo);

    /**
     * 新增患者医生绑定
     *
     * @param bo 患者医生绑定
     * @return 是否新增成功
     */
    Boolean insertByBo(FuPatientDoctorBo bo);

    /**
     * 修改患者医生绑定
     *
     * @param bo 患者医生绑定
     * @return 是否修改成功
     */
    Boolean updateByBo(FuPatientDoctorBo bo);

    /**
     * 校验并批量删除患者医生绑定信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
