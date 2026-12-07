
from scapy.all import *

print("Capturing 10 packets from wired network...")
print("----------------------------------------")

packets = sniff(iface=None, count=10)

for i, packet in enumerate(packets, 1):

    print("\nPacket:", i)

    if Ether in packet:
        print("Ethernet Frame")
        print("Source MAC:", packet[Ether].src)
        print("Destination MAC:", packet[Ether].dst)

    if IP in packet:
        print("IP Packet")
        print("Source IP:", packet[IP].src)
        print("Destination IP:", packet[IP].dst)

    if TCP in packet:
        print("TCP Segment")
        print("Source Port:", packet[TCP].sport)
        print("Destination Port:", packet[TCP].dport)

    if UDP in packet:
        print("UDP Datagram")
        print("Source Port:", packet[UDP].sport)
        print("Destination Port:", packet[UDP].dport)

    print("----------------------------------------")
