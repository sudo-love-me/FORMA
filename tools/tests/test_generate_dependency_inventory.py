import sys
import tempfile
import unittest
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from generate_dependency_inventory import build_bom, collect_components, find_archive_license_files, parse_lockfile, read_pom_licenses


class DependencyInventoryTests(unittest.TestCase):
    def test_parse_lockfile_reads_coordinates_and_configurations(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            path = root / "app" / "gradle.lockfile"
            path.parent.mkdir(parents=True)
            path.write_text("# generated\norg.example:sample:1.2.3=releaseRuntimeClasspath,testRuntimeClasspath\nempty=\n", encoding="utf-8")
            records = parse_lockfile(path, root)
            self.assertEqual(len(records), 1)
            self.assertEqual(records[0]["group"], "org.example")
            self.assertEqual(records[0]["configurations"], ["releaseRuntimeClasspath", "testRuntimeClasspath"])

    def test_parse_lockfile_rejects_malformed_coordinates(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            path = root / "bad.lockfile"
            path.write_text("not-a-module=compileClasspath\n", encoding="utf-8")
            with self.assertRaises(ValueError):
                parse_lockfile(path, root)

    def test_read_pom_licenses_supports_xml_namespaces(self):
        with tempfile.TemporaryDirectory() as temporary:
            path = Path(temporary) / "sample.pom"
            path.write_text(
                """<?xml version="1.0"?>
                <project xmlns="http://maven.apache.org/POM/4.0.0">
                  <licenses><license><name>Apache License, Version 2.0</name>
                  <url>https://www.apache.org/licenses/LICENSE-2.0.txt</url>
                  <distribution>repo</distribution></license></licenses>
                </project>""",
                encoding="utf-8",
            )
            result = read_pom_licenses(path)
            self.assertEqual(result[0]["name"], "Apache License, Version 2.0")
            self.assertEqual(result[0]["distribution"], "repo")

    def test_archive_license_file_is_detected_without_guessing_license(self):
        with tempfile.TemporaryDirectory() as temporary:
            directory = Path(temporary) / "module"
            directory.mkdir()
            with zipfile.ZipFile(directory / "sample.jar", "w") as archive:
                archive.writestr("META-INF/LICENSE.txt", "license text")
            self.assertEqual(find_archive_license_files(directory), ["sample.jar!/META-INF/LICENSE.txt"])

    def test_collect_components_marks_scope_and_unresolved_license(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            cache = root / "cache"
            app_lock = root / "app" / "gradle.lockfile"
            proto_lock = root / "prototype-android" / "gradle.lockfile"
            build_lock = root / "buildscript-gradle.lockfile"
            for path in (app_lock, proto_lock, build_lock):
                path.parent.mkdir(parents=True, exist_ok=True)
            app_lock.write_text("org.example:runtime:1.0=releaseRuntimeClasspath\norg.example:test-only:1.0=testRuntimeClasspath\n", encoding="utf-8")
            proto_lock.write_text("org.example:prototype:1.0=debugRuntimeClasspath\n", encoding="utf-8")
            build_lock.write_text("org.example:build-tool:1.0=classpath\n", encoding="utf-8")
            pom_dir = cache / "org.example" / "runtime" / "1.0" / "hash"
            pom_dir.mkdir(parents=True)
            (pom_dir / "runtime.pom").write_text("<project><licenses><license><name>Apache-2.0</name></license></licenses></project>", encoding="utf-8")
            components = collect_components(root, cache)
            by_name = {x["coordinate"].split(":")[1]: x for x in components}
            self.assertEqual(by_name["runtime"]["license_status"], "declared-in-pom")
            self.assertEqual(by_name["runtime"]["scope"], "required")
            self.assertEqual(by_name["test-only"]["scope"], "optional")
            self.assertEqual(by_name["prototype"]["scope"], "excluded")
            self.assertEqual(by_name["build-tool"]["scope"], "excluded")
            self.assertEqual(by_name["test-only"]["license_status"], "unresolved")

    def test_bom_contains_cyclonedx_metadata(self):
        bom = build_bom([], "1.0.0-rc.1", "abc123")
        self.assertEqual(bom["bomFormat"], "CycloneDX")
        self.assertEqual(bom["specVersion"], "1.6")
        self.assertEqual(bom["metadata"]["component"]["version"], "1.0.0-rc.1")
        self.assertTrue(bom["serialNumber"].startswith("urn:uuid:"))


if __name__ == "__main__":
    unittest.main()
