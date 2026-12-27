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

const INPUT_FILE = resolve(
  import.meta.dirname,
  "../blockbench/partial_snow_layer.json",
);
const OUTPUT_DIR = resolve(
  import.meta.dirname,
  "../common/src/main/resources/assets/a_good_snowman/models/block",
);
const ITEM_OUTPUT_DIR = resolve(
  import.meta.dirname,
  "../common/src/main/resources/assets/a_good_snowman/models/item",
);

const baseModel: SimpleModel = JSON.parse(
  await readFile(INPUT_FILE, { encoding: "utf-8" }),
);

await mkdir(OUTPUT_DIR, { recursive: true });
await mkdir(ITEM_OUTPUT_DIR, { recursive: true });

async function writeBlockModelParts(parts: string[]) {
  for (const part of parts) {
    const element = baseModel.elements.find((element) => element.name === part);
    if (!element) {
      throw new Error(`No element named ${part} in ${INPUT_FILE}`);
    }

    const filename = `${part}.json`;
    const newModel: SimpleModel = {
      textures: baseModel.textures,
      elements: [element],
    };

    console.log(`Writing block model ${filename}`);
    const contents = await format(JSON.stringify(newModel), { parser: "json" });
    await writeFile(resolve(OUTPUT_DIR, filename), contents);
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
    textures: baseModel.textures,
    elements: baseModel.elements.filter((element) =>
      partsSet.has(element.name),
    ),
    ...(overrides ?? {}),
  };

  console.log(`Writing item model ${filename}`);
  const contents = await format(JSON.stringify(newModel), { parser: "json" });
  await writeFile(resolve(OUTPUT_DIR, filename), contents);
}

await writeBlockModelParts(PARTIAL_SNOW_LAYER_PARTS);
await writeBlockModelParts(SNOWBALL_PARTS);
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
