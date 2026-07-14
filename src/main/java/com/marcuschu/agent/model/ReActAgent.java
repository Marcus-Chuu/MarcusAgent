package com.marcuschu.agent.model;


import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class ReActAgent extends BaseAgent {


    /**
     * 处理当前状态并决定下一步行动
     * @return 是否需要执行行动， true 表示需要执行, false 表示不需要执行
     */
    public abstract boolean think();


    /**
     * 执行决定的行动
     * @return 行动执行结果
     */
    public abstract String act();


    /**
     * 执行单个步骤 : 思考和行动
     * @return 步骤执行结果
     */
    @Override
    public String step() {
        try {
            boolean shouldAct = think();
            if (!shouldAct) {
                // 模型不再请求工具，表示本次任务已经得到最终答案。
                if (getState() == AgentState.RUNNING) {
                    setState(AgentState.FINISHED);
                }
                return getFinalResult();
            }
            return act();
        } catch (Exception e) {
            setState(AgentState.ERROR);
            log.error("步骤执行失败 : ", e);
            return "步骤执行失败 : " + e.getMessage();
        }
    }

    /**
     * 无需继续执行工具时返回给调用方的最终结果。
     * 子类可以覆盖此方法，返回模型生成的最终文本。
     */
    protected String getFinalResult() {
        return "思考完成 - 无需继续调用工具";
    }

}
