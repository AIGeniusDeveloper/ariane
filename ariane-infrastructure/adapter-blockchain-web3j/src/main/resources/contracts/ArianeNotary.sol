// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

contract ArianeNotary {
    struct Proof {
        bytes32 dataHash;
        uint256 timestamp;
        address author;
    }

    mapping(bytes32 => Proof) public proofs;

    event Notarized(bytes32 indexed dataHash, address indexed author, uint256 timestamp);

    function notarize(bytes32 _dataHash) public {
        require(proofs[_dataHash].timestamp == 0, "Data already notarized");
        
        proofs[_dataHash] = Proof({
            dataHash: _dataHash,
            timestamp: block.timestamp,
            author: msg.sender
        });

        emit Notarized(_dataHash, msg.sender, block.timestamp);
    }

    function verify(bytes32 _dataHash) public view returns (bool, uint256, address) {
        Proof memory p = proofs[_dataHash];
        return (p.timestamp != 0, p.timestamp, p.author);
    }
}
