import zipfile
import xml.etree.ElementTree as ET
import os

docx_path = r"d:\tracetrust-project\tracetrust-service\Nhom3_KLTN_NguyenHuynhMinhHieu_LeMinhKhoa (1).docx"
output_path = r"d:\tracetrust-project\tracetrust-service\scratch\docx_content.txt"

if not os.path.exists(docx_path):
    print(f"File not found: {docx_path}")
    exit(1)

try:
    with zipfile.ZipFile(docx_path) as z:
        xml_content = z.read('word/document.xml')
        root = ET.fromstring(xml_content)
        
        # namespaces
        ns = {'w': 'http://schemas.openxmlformats.org/wordprocessingml/2006/main'}
        
        paragraphs = []
        for para in root.findall('.//w:p', ns):
            texts = [node.text for node in para.findall('.//w:t', ns) if node.text]
            if texts:
                paragraphs.append("".join(texts))
        
        with open(output_path, "w", encoding="utf-8") as f:
            f.write("\n".join(paragraphs))
        print("Success! Content written to docx_content.txt")
except Exception as e:
    print(f"Error reading docx: {e}")
