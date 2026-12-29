"""Standard-library checks for NEXORA configuration validation."""
import unittest
from launcher import _valid_ip_list


class AllowlistTests(unittest.TestCase):
    def test_valid_ipv4_and_ipv6(self):
        self.assertEqual(_valid_ip_list(["37.111.215.243", "2001:db8::1"]),
                         ["37.111.215.243", "2001:db8::1"])

    def test_invalid_and_duplicate_entries_are_removed(self):
        self.assertEqual(_valid_ip_list(["37.111.215.243", "bad-ip", "37.111.215.243"]),
                         ["37.111.215.243"])

    def test_non_list_is_empty(self):
        self.assertEqual(_valid_ip_list("37.111.215.243"), [])


if __name__ == "__main__":
    unittest.main()
