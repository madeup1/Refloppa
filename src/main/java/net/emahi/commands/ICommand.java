package net.emahi.commands;

public interface ICommand
{
    String[] getNames();
    void execute(String[] args);
}
