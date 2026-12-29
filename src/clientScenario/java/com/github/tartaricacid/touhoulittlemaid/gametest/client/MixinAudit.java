package com.github.tartaricacid.touhoulittlemaid.gametest.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Loads every class our mixins target and stops, so one run reports every injector that no longer matches.
 * The build relaxes the mixin configs for this run only (-PauditMixins).
 */
public class MixinAudit implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        int failures = 0;
        Set<String> targets = new TreeSet<>();
        try {
            for (String config : List.of("touhou_little_maid.mixins.json", "touhou_little_maid_fabric.mixins.json")) {
                collect(config, targets);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Runtime.getRuntime().halt(2);
        }
        for (String target : targets) {
            try {
                Class.forName(target, false, MixinAudit.class.getClassLoader());
            } catch (Throwable t) {
                failures++;
                Throwable root = t;
                while (root.getCause() != null) {
                    root = root.getCause();
                }
                System.out.println("AUDIT cannot load " + target + ": " + root);
            }
        }
        System.out.println("AUDIT loaded " + targets.size() + " targets, " + failures + " failures");
        System.out.flush();
        Runtime.getRuntime().halt(failures == 0 ? 0 : 1);
    }

    private static void collect(String config, Set<String> targets) throws Exception {
        ClassLoader loader = MixinAudit.class.getClassLoader();
        JsonObject json;
        try (InputStream stream = loader.getResourceAsStream(config)) {
            json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        String root = json.get("package").getAsString().replace('.', '/') + "/";
        for (String side : List.of("mixins", "client")) {
            for (JsonElement entry : json.getAsJsonArray(side)) {
                ClassNode node = new ClassNode();
                try (InputStream stream = loader.getResourceAsStream(root + entry.getAsString().replace('.', '/') + ".class")) {
                    new ClassReader(stream).accept(node, ClassReader.SKIP_CODE);
                }
                for (AnnotationNode annotation : node.invisibleAnnotations) {
                    if (!annotation.desc.endsWith("/mixin/Mixin;")) {
                        continue;
                    }
                    for (int i = 0; i < annotation.values.size(); i += 2) {
                        Object name = annotation.values.get(i);
                        if (name.equals("value") || name.equals("targets")) {
                            for (Object target : (List<?>) annotation.values.get(i + 1)) {
                                targets.add(target instanceof Type type ? type.getClassName() : target.toString().replace('/', '.'));
                            }
                        }
                    }
                }
            }
        }
    }
}
