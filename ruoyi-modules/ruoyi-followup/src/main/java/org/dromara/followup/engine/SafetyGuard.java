package org.dromara.followup.engine;

import org.dromara.common.core.utils.StringUtils;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 对话安全守卫：在任何答案抽取之前识别危急、拒访、忙碌、咨询等对话意图。
 * <p>
 * 规则优先（可审计、零延迟、不依赖大模型），宁可误报不可漏报：危急类表述一旦命中立即升级人工。
 */
@Component
public class SafetyGuard {

    public enum Intent {
        /** 自伤自杀倾向 */
        CRISIS,
        /** 急危重症状，需立即就医 */
        EMERGENCY,
        /** 患者已故 */
        DECEASED,
        /** 拒绝随访 */
        OPT_OUT,
        /** 不方便，稍后再联系 */
        BUSY,
        /** 非本人 / 打错 */
        WRONG_PERSON,
        /** 要求人工 */
        HUMAN,
        /** 投诉 / 不满 */
        COMPLAINT,
        /** 咨询诊疗问题（AI 不回答，转医生） */
        CONSULT,
        /** 负面情绪 */
        NEGATIVE,
        /** 没听清 / 请重复 */
        REPEAT,
        /** 不知道 */
        UNKNOWN,
        /** 拒答本题 */
        REFUSE_ITEM
    }

    private static final Pattern CRISIS = Pattern.compile("(不想活|活着没意思|活不下去|想死|自杀|轻生|了结自己|跳楼|割腕|吃安眠药.*(多|一把)|结束生命|死了算了)");
    private static final Pattern EMERGENCY = Pattern.compile("(胸口?(剧痛|特别痛|压着痛|疼得厉害)|喘不(上|过)气|呼吸困难|憋得慌|昏迷|晕倒|晕过去|意识不清|叫不醒|抽搐|大出血|出血不止|吐血|便血很多|黑便|半边身子.*(麻|动不了)|口角歪|说话不清|嘴歪|高烧不退|烧到(39|四十|40)|血压.*(200|二百)|伤口.*(裂开|流脓|化脓))");
    private static final Pattern DECEASED = Pattern.compile("(已经)?(去世|过世|走了|不在了|没了|病故|死了)(了)?");
    private static final Pattern DECEASED_SUBJECT = Pattern.compile("(他|她|老人|病人|患者|我(爸|妈|父亲|母亲|爷爷|奶奶|姥姥|姥爷|外公|外婆|老伴|爱人|丈夫|妻子))");
    private static final Pattern OPT_OUT = Pattern.compile("(别(再)?打了|不要(再)?打|不需要(随访|回访)|不用(随访|回访)|拒绝|骚扰|别烦|把我.*(删|拉黑)|不要再联系)");
    private static final Pattern BUSY = Pattern.compile("(在忙|正忙|开车|在开会|开会呢|上班呢|不方便|晚点|晚一点|待会|等会|过会|稍后|回头再说|改天|没空|现在没时间)");
    private static final Pattern WRONG = Pattern.compile("(打错|不是本人|不认识|没这个人|不是他|不是她|号码错)");
    private static final Pattern HUMAN = Pattern.compile("(转人工|人工服务|找(个)?(真人|医生|护士)|让医生(给我)?打|你是机器人|跟机器说不清)");
    private static final Pattern COMPLAINT = Pattern.compile("(投诉|态度(很|太)?差|太差了|乱收费|没人管|不负责|曝光|12345|找你们领导)");
    private static final Pattern CONSULT = Pattern.compile("(能不能|可不可以|可以.*吗|要不要|需不需要|该不该|怎么办|吃什么药|药.*(怎么吃|停|减|加)|是不是.*(严重|正常|复发)|有没有事|要紧吗|严重吗)");
    private static final Pattern NEGATIVE = Pattern.compile("(难受|痛苦|烦死|焦虑|睡不着|害怕|担心|心情(很)?(差|不好)|绝望|崩溃|生气|气死)");
    private static final Pattern REPEAT = Pattern.compile("^(啊|喂|什么|你说什么|没听清|再说一遍|听不清|嗯\\?|啥)[？?。!！]*$");
    private static final Pattern UNKNOWN = Pattern.compile("(不知道|不清楚|不记得|忘了|说不好|不确定|没量|没测)");
    private static final Pattern REFUSE = Pattern.compile("(不想说|不方便说|不告诉你|隐私|跳过)");

    /**
     * 识别意图集合（可同时命中多个，如 咨询 + 负面情绪）。
     */
    public Set<Intent> detect(String text) {
        Set<Intent> set = EnumSet.noneOf(Intent.class);
        if (StringUtils.isBlank(text)) {
            set.add(Intent.REPEAT);
            return set;
        }
        String t = text.replaceAll("\\s", "");
        if (CRISIS.matcher(t).find()) {
            set.add(Intent.CRISIS);
        }
        if (EMERGENCY.matcher(t).find()) {
            set.add(Intent.EMERGENCY);
        }
        if (DECEASED.matcher(t).find() && DECEASED_SUBJECT.matcher(t).find() && !t.contains("差点")) {
            set.add(Intent.DECEASED);
        }
        if (OPT_OUT.matcher(t).find()) {
            set.add(Intent.OPT_OUT);
        }
        if (BUSY.matcher(t).find()) {
            set.add(Intent.BUSY);
        }
        if (WRONG.matcher(t).find()) {
            set.add(Intent.WRONG_PERSON);
        }
        if (HUMAN.matcher(t).find()) {
            set.add(Intent.HUMAN);
        }
        if (COMPLAINT.matcher(t).find()) {
            set.add(Intent.COMPLAINT);
        }
        if (CONSULT.matcher(t).find()) {
            set.add(Intent.CONSULT);
        }
        if (NEGATIVE.matcher(t).find()) {
            set.add(Intent.NEGATIVE);
        }
        if (REPEAT.matcher(t).find()) {
            set.add(Intent.REPEAT);
        }
        if (UNKNOWN.matcher(t).find()) {
            set.add(Intent.UNKNOWN);
        }
        if (REFUSE.matcher(t).find()) {
            set.add(Intent.REFUSE_ITEM);
        }
        return set;
    }

    /** 需要立即终止 AI 流程的意图 */
    public static final List<Intent> TERMINAL = List.of(Intent.CRISIS, Intent.EMERGENCY, Intent.DECEASED,
        Intent.OPT_OUT, Intent.WRONG_PERSON, Intent.HUMAN);
}
