package com.family.fantasydimensions.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Builds entity model layers from the JSON files written by tools/gen_entities.py.
 * The same file drives the texture painter, so geometry and UVs always match.
 */
public final class JsonModels {
	private JsonModels() {
	}

	public static LayerDefinition load(String name) {
		return load(name, 0.0F);
	}

	/** Maps every part name in a model file to its parent's name (null for top-level parts). */
	public static Map<String, String> parents(String name) {
		String path = "/assets/fantasydimensions/entity_models/" + name + ".json";
		try (InputStream in = JsonModels.class.getResourceAsStream(path)) {
			if (in == null) {
				throw new IllegalStateException("Missing entity model " + path);
			}
			JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
			Map<String, String> out = new HashMap<>();
			for (JsonElement e : root.getAsJsonArray("parts")) {
				JsonObject part = e.getAsJsonObject();
				out.put(part.get("name").getAsString(), part.get("parent").isJsonNull() ? null : part.get("parent").getAsString());
			}
			return out;
		} catch (java.io.IOException ex) {
			throw new IllegalStateException("Could not read entity model " + path, ex);
		}
	}

	/** @param inflate extra size added to every cube (used for armour overlays). */
	public static LayerDefinition load(String name, float inflate) {
		String path = "/assets/fantasydimensions/entity_models/" + name + ".json";
		try (InputStream in = JsonModels.class.getResourceAsStream(path)) {
			if (in == null) {
				throw new IllegalStateException("Missing entity model " + path);
			}
			JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
			JsonArray size = root.getAsJsonArray("texture_size");
			MeshDefinition mesh = new MeshDefinition();
			Map<String, PartDefinition> parts = new HashMap<>();
			parts.put(null, mesh.getRoot());
			for (JsonElement e : root.getAsJsonArray("parts")) {
				JsonObject part = e.getAsJsonObject();
				String parent = part.get("parent").isJsonNull() ? null : part.get("parent").getAsString();
				CubeListBuilder cubes = CubeListBuilder.create();
				for (JsonElement ce : part.getAsJsonArray("cubes")) {
					JsonObject cube = ce.getAsJsonObject();
					JsonArray uv = cube.getAsJsonArray("uv");
					JsonArray o = cube.getAsJsonArray("origin");
					JsonArray s = cube.getAsJsonArray("size");
					float grow = cube.get("inflate").getAsFloat() + inflate;
					cubes.texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt())
						.mirror(cube.get("mirror").getAsBoolean())
						.addBox(o.get(0).getAsFloat(), o.get(1).getAsFloat(), o.get(2).getAsFloat(),
							s.get(0).getAsFloat(), s.get(1).getAsFloat(), s.get(2).getAsFloat(), new CubeDeformation(grow));
				}
				JsonArray p = part.getAsJsonArray("pivot");
				JsonArray r = part.getAsJsonArray("rotation");
				PartDefinition def = parts.get(parent).addOrReplaceChild(part.get("name").getAsString(), cubes,
					PartPose.offsetAndRotation(p.get(0).getAsFloat(), p.get(1).getAsFloat(), p.get(2).getAsFloat(),
						r.get(0).getAsFloat(), r.get(1).getAsFloat(), r.get(2).getAsFloat()));
				parts.put(part.get("name").getAsString(), def);
			}
			return LayerDefinition.create(mesh, size.get(0).getAsInt(), size.get(1).getAsInt());
		} catch (java.io.IOException ex) {
			throw new IllegalStateException("Could not read entity model " + path, ex);
		}
	}
}
