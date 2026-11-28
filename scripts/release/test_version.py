"""Unit tests for the release SemVer/installer mapping."""
import unittest
from version import parse, release_data


class ReleaseVersionTest(unittest.TestCase):
    def test_release_sequence(self):
        versions = ["0.1.0-alpha.1", "0.1.0-alpha.2", "0.1.0-beta.1",
                    "0.1.0-rc.1", "0.1.0"]
        self.assertEqual(sorted(versions, key=parse), versions)

    def test_preview_monotonic_installer(self):
        x = release_data("0.1.0-rc.2", 123, ["v0.1.0-alpha.1"])
        self.assertEqual(x["package_version"], "1.0.123")
        self.assertEqual(x["channel"], "preview")
        self.assertEqual(x["tag"], "v0.1.0-rc.2")

    def test_stable_installer(self):
        x = release_data("0.2.1", 124, ["v0.2.1-rc.1"])
        self.assertEqual(x["package_version"], "0.2.1")
        self.assertEqual(x["channel"], "stable")

    def test_never_reuse_or_downgrade_tag(self):
        for v in ("0.1.0-alpha.2", "0.1.0-beta.1"):
            with self.assertRaises(ValueError):
                release_data(v, 12, ["v0.1.0-beta.1"])

    def test_invalid_versions(self):
        for version in ("0.1.0-SNAPSHOT", "01.2.3", "0.1.0-alpha.01",
                        "0.1.0+build.4", "0.1", "256.0.0", "0.1.65536",
                        "0.1.0-preview.1"):
            with self.subTest(version=version), self.assertRaises(ValueError):
                parse(version)

    def test_run_limit(self):
        with self.assertRaises(ValueError):
            release_data("0.1.0-alpha.1", 65536)


if __name__ == "__main__":
    unittest.main()
