package net.emahi.addons;

public abstract class EmahiAddon
{
    private final String name;
    private final String url;
    private final String description;
    private final String authors;

    public EmahiAddon(String name, String description, String authors, String url)
    {
        this.name = name;
        this.url = url;
        this.description = description;
        this.authors = authors;
    }

    public EmahiAddon(String name, String description, String authors)
    {
        this(name, description, authors, "");
    }

    public abstract void init();
}
