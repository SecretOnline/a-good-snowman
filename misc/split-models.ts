import { mkdir, readFile, writeFile } from "node:fs/promises";
import { resolve } from "node:path";
import { format } from "prettier";

type ModelElement = {
  name: string;
  [key: string]: unknown;
};

type SimpleModel = {
  parent?: string;
  textures: Record<string, string>;
  elements: ModelElement[];
};

const PARTIAL_SNOW_LAYER_PARTS = [
  "partial_snow_layer_corner_ne",
  "partial_snow_layer_corner_nw",
  "partial_snow_layer_corner_se",
  "partial_snow_layer_corner_sw",
  "partial_snow_layer_side_n",
  "partial_snow_layer_side_e",
  "partial_snow_layer_side_s",
  "partial_snow_layer_side_w",
];
const SNOWBALL_PARTS = [
  "snowball_small",
  "snowball_medium",
  "snowball_large",
  "snowball_small_on_large",
  "snowball_medium_on_large",
  "snowball_small_on_medium",
  "snowball_small_on_medium_large",
];
const DECORATION_PART_COLLECTIONS: Record<string, string[]> = {
  template_bit: ["template_bit"],
  template_carrot: ["template_carrot"],
  stick: ["stick_branch", "stick_leaves"],
};
const WEARABLE_PART_COLLECTIONS: Record<string, string[]> = {
  scarf: ["snowball_medium_clothing", "snowball_medium_clothing_overlay"],
};
const HAT_PART_COLLECTIONS: Record<string, string[]> = {
  stovepipe_hat: ["crown", "hatband", "brim"],
};

const BLOCK_INPUT_FILE = resolve(
  import.meta.dirname,
  "../blockbench/partial_snow_layer.json",
);
const DECORATION_TEMPLATE_INPUT_FILE = resolve(
  import.meta.dirname,
  "../blockbench/decorations.json",
);
const HAT_INPUT_FILE = resolve(import.meta.dirname, "../blockbench/hat.json");
const BLOCK_OUTPUT_DIR = resolve(
  import.meta.dirname,
  "../common/src/main/resources/assets/a_good_snowman/models/block",
);
const ITEM_OUTPUT_DIR = resolve(
  import.meta.dirname,
  "../common/src/main/resources/assets/a_good_snowman/models/item",
);
const DECORATION_OUTPUT_DIR = resolve(
  import.meta.dirname,
  "../common/src/main/resources/assets/a_good_snowman/models/snowman_decoration",
);
const WEARABLE_OUTPUT_DIR = resolve(
  import.meta.dirname,
  "../common/src/main/resources/assets/a_good_snowman/models/snowman_wearable",
);

const baseBlockModel: SimpleModel = JSON.parse(
  await readFile(BLOCK_INPUT_FILE, { encoding: "utf-8" }),
);
const decorationBlockModel: SimpleModel = JSON.parse(
  await readFile(DECORATION_TEMPLATE_INPUT_FILE, { encoding: "utf-8" }),
);
const hatModel: SimpleModel = JSON.parse(
  await readFile(HAT_INPUT_FILE, { encoding: "utf-8" }),
);

await mkdir(BLOCK_OUTPUT_DIR, { recursive: true });
await mkdir(ITEM_OUTPUT_DIR, { recursive: true });
await mkdir(DECORATION_OUTPUT_DIR, { recursive: true });
await mkdir(WEARABLE_OUTPUT_DIR, { recursive: true });

async function writeBlockModelParts(
  parts: string[],
  overrides?: Partial<SimpleModel>,
) {
  for (const part of parts) {
    const element = baseBlockModel.elements.find(
      (element) => element.name === part,
    );
    if (!element) {
      throw new Error(`No element named ${part} in ${BLOCK_INPUT_FILE}`);
    }

    const filename = `${part}.json`;
    const newModel: SimpleModel = {
      textures: baseBlockModel.textures,
      elements: [element],
      ...overrides,
    };

    console.log(`Writing block model ${filename}`);
    const contents = await format(JSON.stringify(newModel), { parser: "json" });
    await writeFile(resolve(BLOCK_OUTPUT_DIR, filename), contents);
  }
}

async function writeDecorationModelParts(
  collections: Record<string, string[]>,
) {
  for (const [id, parts] of Object.entries(collections)) {
    const elements = decorationBlockModel.elements.filter((element) =>
      parts.includes(element.name),
    );
    if (elements.length === 0) {
      throw new Error(
        `No elements in collection ${id} in ${DECORATION_TEMPLATE_INPUT_FILE}`,
      );
    }

    const filename = `${id}.json`;
    const newModel: SimpleModel = {
      textures: { particle: "#texture" },
      elements,
    };

    console.log(`Writing decoration model ${filename}`);
    const contents = await format(JSON.stringify(newModel), { parser: "json" });
    await writeFile(resolve(DECORATION_OUTPUT_DIR, filename), contents);
  }
}

async function writeWearableModelParts(collections: Record<string, string[]>) {
  for (const [id, parts] of Object.entries(collections)) {
    const elements = baseBlockModel.elements.filter((element) =>
      parts.includes(element.name),
    );
    if (elements.length === 0) {
      throw new Error(`No elements in collection ${id} in ${BLOCK_INPUT_FILE}`);
    }

    const filename = `${id}.json`;
    const newModel: SimpleModel = {
      textures: { particle: "#texture" },
      elements,
    };

    console.log(`Writing wearable model ${filename}`);
    const contents = await format(JSON.stringify(newModel), { parser: "json" });
    await writeFile(resolve(WEARABLE_OUTPUT_DIR, filename), contents);
  }
}

async function writeItemModelCombined(
  name: string,
  parts: string[],
  overrides?: Partial<SimpleModel>,
) {
  const partsSet = new Set(parts);

  const filename = `${name}.json`;
  const newModel: SimpleModel = {
    textures: baseBlockModel.textures,
    elements: baseBlockModel.elements.filter((element) =>
      partsSet.has(element.name),
    ),
    ...overrides,
  };

  console.log(`Writing item model ${filename}`);
  const contents = await format(JSON.stringify(newModel), { parser: "json" });
  await writeFile(resolve(BLOCK_OUTPUT_DIR, filename), contents);
}

async function writeHatModelParts(collections: Record<string, string[]>) {
  for (const [id, parts] of Object.entries(collections)) {
    const elements = hatModel.elements.filter((element) =>
      parts.includes(element.name),
    );
    if (elements.length === 0) {
      throw new Error(`No elements in collection ${id} in ${HAT_INPUT_FILE}`);
    }

    const filename = `${id}.json`;
    const newModel: SimpleModel = {
      textures: { particle: "#texture" },
      elements,
    };

    console.log(`Writing wearable model ${filename}`);
    const contents = await format(JSON.stringify(newModel), { parser: "json" });
    await writeFile(resolve(ITEM_OUTPUT_DIR, filename), contents);
  }
}

await writeBlockModelParts(PARTIAL_SNOW_LAYER_PARTS, {
  parent: "block/thin_block",
});
await writeBlockModelParts(SNOWBALL_PARTS, {
  parent: "block/block",
});
await writeItemModelCombined("partial_snow_layer", PARTIAL_SNOW_LAYER_PARTS, {
  parent: "block/thin_block",
});
await writeItemModelCombined("snowball", ["snowball_large"], {
  parent: "block/block",
});
await writeItemModelCombined(
  "snowman",
  [
    "snowball_large",
    "snowball_medium_on_large",
    "snowball_small_on_medium_large",
  ],
  {
    parent: "block/block",
  },
);
await writeDecorationModelParts(DECORATION_PART_COLLECTIONS);
await writeWearableModelParts(WEARABLE_PART_COLLECTIONS);
await writeHatModelParts(HAT_PART_COLLECTIONS);
