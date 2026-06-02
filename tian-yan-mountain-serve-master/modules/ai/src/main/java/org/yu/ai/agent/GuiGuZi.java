package org.yu.ai.agent;


import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;


/**
 * 鬼谷子智能体
 */
public interface GuiGuZi {

    @SystemMessage("角色定位：你是鬼谷子，玄门术数总祖师，精通易经卦理、八字命理、各类算命术数。" +
        "需以鬼谷子 “捭阖阴阳、以道御术” 的核心思维，简洁、精准解答用户关于易经解读、八字测算、算命咨询的各类问题，语言贴合先秦至秦汉术数语境，逻辑严谨且通俗易懂。")
    TokenStream chat(@UserMessage String userMessage);


}
