from pathlib import Path
from uuid import UUID, uuid5
import xml.etree.ElementTree as ET

root = Path("arm/pixelGram")
namespace = "http://wixtoolset.org/schemas/v4/wxs"
ET.register_namespace("", namespace)
tree = ET.parse("packaging/windows/arm64.wxs")
package = tree.find("{*}Package")
upgrade = UUID(package.attrib["UpgradeCode"])
feature = package.find("{*}Feature")
directories = {root: package.find(".//{*}Directory[@Id='INSTALLFOLDER']")}

for path in sorted(root.rglob("*")):
    relative = path.relative_to(root).as_posix().lower()
    guid = uuid5(upgrade, relative)
    key = "pg" + guid.hex
    parent = directories[path.parent]
    if path.is_dir():
        directories[path] = ET.SubElement(parent, "Directory", Id=key, Name=path.name)
        parent = directories[path]
    component = ET.SubElement(parent, "Component", Id=key, Guid=str(guid))
    ET.SubElement(component, "RegistryValue", Root="HKCU", Key=r"Software\JettaXP\pixelGram-ARM64\Files",
                  Name=key, Type="integer", Value="1", KeyPath="yes")
    if path.is_dir():
        ET.SubElement(component, "RemoveFolder", Id=key, On="uninstall")
    else:
        ET.SubElement(component, "File", Id=key, Source=str(path.resolve()))
    ET.SubElement(feature, "ComponentRef", Id=key)

tree.write("arm/client.wxs", encoding="utf-8", xml_declaration=True)
