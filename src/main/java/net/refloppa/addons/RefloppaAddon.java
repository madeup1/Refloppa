package net.refloppa.addons;

public abstract class RefloppaAddon
{
    private final String name;
    private final String url;
    private final String description;
    private final String authors;

    public RefloppaAddon(String name, String description, String authors, String url)
    {
        this.name = name;
        this.url = url;
        this.description = description;
        this.authors = authors;
    }

    public RefloppaAddon(String name, String description, String authors)
    {
        this(name, description, authors, "");
    }

    public abstract void init();
}
