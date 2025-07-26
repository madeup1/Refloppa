package net.emahi.managers;

import com.google.gson.*;
import com.google.gson.stream.JsonWriter;
import net.emahi.EmahiClient;
import net.emahi.scripting.*;
import net.emahi.scripting.actions.*;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;

public class ScriptManager
{
    public static EmahiScript selected = null;
    public static EmahiScriptContext context = null;
    public static HashMap<String, EmahiScript> scripts = new HashMap<>();
    public static HashMap<String, IActionFactory> factories = new HashMap<>();

    public static File scriptFolder = new File(EmahiClient.mc.mcDataDir + "/config/EmahiClient/scripts/");



    static
    {
        factories.put("chat", ChatAction::new);
        factories.put("click", ClickAction::new);
        factories.put("hotbar", HotbarAction::new);
        factories.put("pet", PetAction::new);
        factories.put("sneak", SneakAction::new);
        factories.put("wait", WaitAction::new);
        factories.put("wardrobe", WardrobeAction::new);

        if (!scriptFolder.exists()) {
            boolean created = scriptFolder.mkdirs();
            if (created) {
                System.out.println("Script folder created at: " + scriptFolder.getAbsolutePath());
            } else {
                System.out.println("Failed to create script folder at: " + scriptFolder.getAbsolutePath());
            }
        }

        load();
    }

    public static void init()
    {
        load();
    }

    public static void save()
    {
        ScriptManager.scripts.forEach((k, v) -> {
            try
            {
                saveFile(v);
            } catch (IOException e)
            {
                throw new RuntimeException(e);
            }
        });
    }

    public static void load()
    {
        File[] files = scriptFolder.listFiles();

        if (files == null)
            return;

        for (File file : files) {
            if (file.isFile() && file.getName().endsWith(".sc")) {
                System.out.println("Found .sc file: " + file.getName());
                // Add your file-handling logic here

                try
                {
                    loadFile(file);
                } catch (Exception e)
                {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    public static void loadScript(String name) throws Exception
    {
        loadFile(new File(scriptFolder + "/" + name + ".sc"));
    }

    public static void loadFile(File file) throws Exception
    {
        System.out.println("Path: " + file.toPath());

        JsonElement element = new JsonParser().parse(new FileReader(file));

        if (element == null)
        {
            System.out.println("Invalud json!");

            return;
        }

        JsonObject scriptObj = element.getAsJsonObject();
        String name = scriptObj.get("name").getAsString();

        EmahiScript script = new EmahiScript(name);

        JsonArray arr = scriptObj.get("actions").getAsJsonArray();

        arr.forEach(c -> {
            if (c.isJsonObject())
            {
                JsonObject obj = c.getAsJsonObject();
                String type = obj.get("type").getAsString();

                IActionFactory factory = ScriptManager.factories.get(type);

                if (factory == null)
                    return;

                Action action = factory.make();

                Arrays.stream(action
                        .getClass()
                        .getFields())
                        .filter(a -> a.isAnnotationPresent(ScriptValue.class))
                        .forEach(a -> {
                            ScriptValue v = a.getAnnotation(ScriptValue.class);
                            Object o = null;
                            String field = a.getName();

                            switch (v.value())
                            {
                                case Int:
                                    o = obj.get(field).getAsInt();
                                    break;
                                case String:
                                    o = obj.get(field).getAsString();
                                    break;
                                case Boolean:
                                    o = obj.get(field).getAsBoolean();
                                    break;
                            }

                            try
                            {
                                a.set(action, o);
                            } catch (IllegalAccessException e)
                            {
                                throw new RuntimeException(e);
                            }
                        });

                script.actions.add(action);
            }
        });

        ScriptManager.put(name, script);

        System.out.println("Loaded " + name + ".sc!");
    }

    public static void saveFile(EmahiScript script) throws IOException
    {
        JsonObject obj = new JsonObject();

        obj.addProperty("name", script.name);

        JsonArray array = new JsonArray();

        script.actions.forEach(c -> {
            JsonObject object = new JsonObject();
            Arrays.stream(c.getClass().getFields())
                    .filter(k -> k.isAnnotationPresent(ScriptValue.class))
                    .forEach(k -> {
                        ScriptValue value = k.getAnnotation(ScriptValue.class);
                        try
                        {
                            switch (value.value())
                            {
                                case Int:
                                    object.addProperty(k.getName(), (int) k.get(c));
                                    break;
                                case Boolean:
                                    object.addProperty(k.getName(), (Boolean) k.get(c));
                                    break;
                                case String:
                                    object.addProperty(k.getName(), (String) k.get(c));
                                    break;
                            }
                        } catch (Exception e)
                        {
                            throw new RuntimeException(e);
                        }
                    });

            object.addProperty("type", c.id());

            array.add(object);
        });

        obj.add("actions", array);

        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        File file = new File(scriptFolder, script.name + ".sc");

        if (!file.exists() || file.createNewFile())
            System.out.println("Created file!");

        Files.write(file.toPath(), gson.toJson(obj).getBytes(StandardCharsets.UTF_8));

        System.out.println("Saved " + script.name);
    }

    public static boolean execute(String scriptName)
    {
        EmahiScript script = scripts.get(scriptName);

        if (script == null)
        {
            return false;
        }

        context = new EmahiScriptContext(script);

        return true;
    }

    public static void frame()
    {

    }

    public static EmahiScript get(String name)
    {
        return scripts.get(name);
    }

    public static void put(String name, EmahiScript script)
    {
        scripts.put(name, script);
    }
}
