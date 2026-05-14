package vip.xiaonuo.client.modular.wikiagent.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Wiki Agent配置属性
 *
 * @author yy
 * @date  2026/05/04
 **/
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "wiki.agent")
public class WikiAgentProperties {

    /** DeepSeek API key */
    private String deepseekApiKey = "";

    /** DeepSeek 模型名称 */
    private String deepseekModel = "deepseek-chat";

    /** DeepSeek API base URL */
    private String deepseekBaseUrl = "https://api.deepseek.com/v1";

    /** Wiki目录路径（相对或绝对路径） */
    private String wikiPath = "../wiki";

    /** Python可执行文件路径 */
    private String pythonPath = "python";

    /** Conda环境名（不为空时优先使用 conda run -n <env> python） */
    private String condaEnv = "langchain_1_env";

    /** 是否启用Agent功能 */
    private Boolean enabled = true;

    /** ProcessBuilder超时时间（毫秒） */
    private Integer processTimeout = 60000;
}
