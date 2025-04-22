package net.refloppa.commands;

public interface ICommand
{
    String[] getNames();
    void execute(String[] args);
}
