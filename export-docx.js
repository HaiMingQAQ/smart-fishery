const { Document, Packer, Paragraph, TextRun, HeadingLevel, AlignmentType, BorderStyle } = require("docx");
const fs = require("fs");

function parseMdToDocx(mdContent, title) {
  const lines = mdContent.split("\n");
  const children = [];

  children.push(new Paragraph({
    heading: HeadingLevel.HEADING_1,
    alignment: AlignmentType.CENTER,
    spacing: { after: 300 },
    children: [new TextRun({ text: title, bold: true, size: 36 })],
  }));

  for (const line of lines) {
    const trimmed = line.trim();
    if (!trimmed) {
      children.push(new Paragraph({ spacing: { after: 100 }, children: [] }));
      continue;
    }
    if (trimmed === "---") continue;

    // Heading 2
    if (trimmed.startsWith("## ")) {
      children.push(new Paragraph({
        heading: HeadingLevel.HEADING_2,
        spacing: { before: 300, after: 150 },
        children: [new TextRun({ text: trimmed.replace("## ", ""), bold: true, size: 28 })],
      }));
      continue;
    }

    // Heading 3
    if (trimmed.startsWith("### ")) {
      children.push(new Paragraph({
        heading: HeadingLevel.HEADING_3,
        spacing: { before: 200, after: 100 },
        children: [new TextRun({ text: trimmed.replace("### ", ""), bold: true, size: 24 })],
      }));
      continue;
    }

    // Table row - convert to text
    if (trimmed.startsWith("|") && trimmed.endsWith("|")) {
      if (trimmed.match(/^\|[\s\-|]+\|$/)) continue;
      const cells = trimmed.split("|").filter(c => c.trim() !== "").map(c => c.trim());
      children.push(new Paragraph({
        indent: { left: 360 },
        spacing: { before: 40, after: 40 },
        children: [new TextRun({ text: cells.join("  |  "), size: 20 })],
      }));
      continue;
    }

    // List item
    if (trimmed.startsWith("- ")) {
      children.push(new Paragraph({
        indent: { left: 720 },
        spacing: { before: 40, after: 40 },
        children: [
          new TextRun({ text: "• ", size: 20 }),
          ...parseInline(trimmed.replace("- ", "")),
        ],
      }));
      continue;
    }

    // Numbered list
    if (/^\d+\./.test(trimmed)) {
      children.push(new Paragraph({
        indent: { left: 720 },
        spacing: { before: 40, after: 40 },
        children: parseInline(trimmed),
      }));
      continue;
    }

    // Code block
    if (trimmed.startsWith("`") && trimmed.endsWith("`")) {
      children.push(new Paragraph({
        indent: { left: 360 },
        spacing: { before: 80, after: 80 },
        children: [new TextRun({ text: trimmed.replace(/`/g, ""), size: 18, font: "Consolas" })],
      }));
      continue;
    }

    // Blockquote
    if (trimmed.startsWith("> ")) {
      children.push(new Paragraph({
        indent: { left: 720 },
        spacing: { before: 100, after: 100 },
        border: { left: { style: BorderStyle.SINGLE, size: 3, color: "409EFF" } },
        children: [new TextRun({ text: trimmed.replace("> ", ""), size: 20, italics: true, color: "666666" })],
      }));
      continue;
    }

    // Regular text
    children.push(new Paragraph({
      spacing: { before: 60, after: 60 },
      children: parseInline(trimmed),
    }));
  }

  return new Document({
    sections: [{
      properties: {
        page: { margin: { top: 1440, right: 1440, bottom: 1440, left: 1440 } },
      },
      children,
    }],
  });
}

function parseInline(text) {
  const runs = [];
  const parts = text.split(/(\*\*[^*]+\*\*|`[^`]+`)/g);
  for (const part of parts) {
    if (part.startsWith("**") && part.endsWith("**")) {
      runs.push(new TextRun({ text: part.replace(/\*\*/g, ""), bold: true, size: 20 }));
    } else if (part.startsWith("`") && part.endsWith("`")) {
      runs.push(new TextRun({ text: part.replace(/`/g, ""), size: 18, font: "Consolas" }));
    } else {
      runs.push(new TextRun({ text: part, size: 20 }));
    }
  }
  return runs;
}

(async () => {
  const demoMd = fs.readFileSync("演示路线.md", "utf-8");
  const demoDoc = parseMdToDocx(demoMd, "智慧渔业管理系统 - 演示路线");
  const demoBuf = await Packer.toBuffer(demoDoc);
  fs.writeFileSync("演示路线.docx", demoBuf);
  console.log("OK: 演示路线.docx");
// Convert 演讲稿
  const speechMd = fs.readFileSync("演讲稿.md", "utf-8");
  const speechDoc = parseMdToDocx(speechMd, "智慧渔业管理系统 - 演讲稿");
  const speechBuf = await Packer.toBuffer(speechDoc);
  fs.writeFileSync("演讲稿.docx", speechBuf);
  console.log("OK: 演讲稿.docx");

  // Convert 系统说明文档
  const sysMd = fs.readFileSync("系统说明文档.md", "utf-8");
  const sysDoc = parseMdToDocx(sysMd, "智慧渔业管理系统 - 系统说明文档");
  const sysBuf = await Packer.toBuffer(sysDoc);
  fs.writeFileSync("系统说明文档.docx", sysBuf);
  console.log("OK: 系统说明文档.docx");
})();
