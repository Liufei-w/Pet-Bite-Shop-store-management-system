# -*- coding: utf-8 -*-
"""Chuyển các file Markdown bộ câu hỏi hội đồng sang HTML rồi in PDF bằng Chrome."""
import re
import subprocess
from pathlib import Path

import markdown

ROOT = Path(__file__).resolve().parent
CHROME = Path(r"C:\Program Files\Google\Chrome\Application\chrome.exe")

FILES = [
    "01_100_cau_noi_dung_de_tai.md",
    "02_50_cau_ban_hang.md",
    "03_50_cau_dashboard.md",
    "04_50_cau_thong_ke_bao_cao.md",
]

CSS = """
@page { size: A4; margin: 16mm 14mm 16mm 14mm; }
* { box-sizing: border-box; }
body {
  font-family: "Segoe UI", "Times New Roman", Arial, sans-serif;
  font-size: 12pt;
  line-height: 1.45;
  color: #1c2430;
  margin: 0;
}
h1 {
  font-size: 18pt;
  line-height: 1.3;
  color: #12315a;
  margin: 0 0 8px;
}
h2 {
  font-size: 13.5pt;
  color: #12315a;
  margin: 18px 0 8px;
  padding-bottom: 4px;
  border-bottom: 1.5px solid #d5deea;
  page-break-after: avoid;
}
p { margin: 0 0 8px; }
hr { border: none; border-top: 1px solid #d5deea; margin: 12px 0; }
p.cau {
  margin-top: 12px;
  page-break-inside: avoid;
  page-break-after: avoid;
}
p.cau strong:first-child { color: #12315a; }
p.dapan {
  background: #f4f7fb;
  border-left: 3px solid #2f6fed;
  padding: 6px 10px;
  margin: 0 0 10px;
  page-break-inside: avoid;
}
code {
  font-family: Consolas, "Courier New", monospace;
  font-size: 10.5pt;
  background: #eef2f6;
  padding: 0 3px;
}
"""


def to_html(md_text: str, title: str) -> str:
    body = markdown.markdown(md_text, extensions=["extra", "sane_lists"])
    body = re.sub(
        r"<p><strong>(Câu \d+\.)",
        r'<p class="cau"><strong>\1',
        body,
    )
    body = re.sub(
        r"<p><strong>Đáp án:",
        r'<p class="dapan"><strong>Đáp án:',
        body,
    )
    return f"""<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="utf-8"/>
<title>{title}</title>
<style>{CSS}</style>
</head>
<body>
{body}
</body>
</html>
"""


def main() -> None:
    for name in FILES:
        md_path = ROOT / name
        html_path = ROOT / (md_path.stem + ".html")
        pdf_path = ROOT / (md_path.stem + ".pdf")
        title = md_path.stem.replace("_", " ")
        html_path.write_text(to_html(md_path.read_text(encoding="utf-8"), title), encoding="utf-8")
        subprocess.run(
            [
                str(CHROME),
                "--headless=new",
                "--disable-gpu",
                "--no-pdf-header-footer",
                f"--print-to-pdf={pdf_path}",
                html_path.as_uri(),
            ],
            check=True,
            capture_output=True,
        )
        html_path.unlink()
        print(f"{pdf_path.name}  {pdf_path.stat().st_size} bytes")


if __name__ == "__main__":
    main()
