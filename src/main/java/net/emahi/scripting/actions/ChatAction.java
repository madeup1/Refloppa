package net.emahi.scripting.actions;

import net.emahi.EmahiClient;
import net.emahi.scripting.Action;
import net.emahi.scripting.ScriptValue;
import net.emahi.scripting.ValueType;

public class ChatAction extends Action
{
    // any message u want sent in chat
    @ScriptValue(ValueType.String)
    public String message = "default message";


    @Override
    public String getName()
    {
        return "Chat Action";
    }

    @Override
    public void execute()
    {
        EmahiClient.mc.thePlayer.sendChatMessage(message);
    }

    @Override
    public void reset()
    {

    }

    @Override
    public String id()
    {
        return "chat";
    }
}
