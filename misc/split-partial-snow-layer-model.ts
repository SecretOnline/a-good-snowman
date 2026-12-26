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
  "corner_ne",
  "corner_nw",
  "corner_se",
  "corner_sw",
  "side_n",
  "side_e",
  "side_s",
  "side_w",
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

async function writeBlockModelParts(prefix: string, parts: string[]) {
  for (const part of parts) {
    const element = baseModel.elements.find((element) => element.name === part);
    if (!element) {
      throw new Error(`No element named ${part} in ${INPUT_FILE}`);
    }

    const filename = `${prefix}_${part}.json`;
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

await writeBlockModelParts("partial_snow_layer", PARTIAL_SNOW_LAYER_PARTS);
await writeItemModelCombined("partial_snow_layer", PARTIAL_SNOW_LAYER_PARTS, {
  parent: "block/thin_block",
});
