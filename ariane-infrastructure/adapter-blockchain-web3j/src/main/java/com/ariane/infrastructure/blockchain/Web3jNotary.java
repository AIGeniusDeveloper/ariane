package com.ariane.infrastructure.blockchain;

import com.ariane.domain.KnowledgeNode;
import com.ariane.domain.port.IBlockchainNotary;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.generated.Bytes32;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.Hash;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.RawTransactionManager;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.DefaultGasProvider;
import org.web3j.utils.Numeric;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Web3jNotary implements IBlockchainNotary {

    private final Web3j web3j;
    private final Credentials credentials;
    // Local Anvil address for ArianeNotary
    private static final String CONTRACT_ADDRESS = "0x5FbDB2315678afecb367f032d93F642f64180aa3";

    public Web3jNotary() {
        this.web3j = Web3j.build(new HttpService("http://localhost:8545"));
        // Standard Anvil private key #0
        this.credentials = Credentials.create("0xac0974bec39a17e36ba4a6b4d238ff944bacb478cbed5efcae784d7bf4f2ff80");
    }

    @Override
    public String anchor(List<KnowledgeNode> nodes) {
        String data = nodes.stream()
                .map(node -> node.id() + ":" + node.concept())
                .sorted()
                .collect(Collectors.joining("|"));

        byte[] hashBytes = Hash.sha3(data.getBytes());

        try {
            Function function = new Function(
                    "notarize",
                    Collections.singletonList(new Bytes32(hashBytes)),
                    Collections.emptyList());

            String encodedFunction = FunctionEncoder.encode(function);

            TransactionManager txManager = new RawTransactionManager(web3j, credentials);
            org.web3j.protocol.core.methods.response.EthSendTransaction sendTx = txManager.sendTransaction(
                    DefaultGasProvider.GAS_PRICE,
                    DefaultGasProvider.GAS_LIMIT,
                    CONTRACT_ADDRESS,
                    encodedFunction,
                    java.math.BigInteger.ZERO);

            if (sendTx.hasError()) {
                throw new RuntimeException("Transaction error: " + sendTx.getError().getMessage());
            }

            return sendTx.getTransactionHash();
        } catch (Exception e) {
            System.err.println("Blockchain notarization failed: " + e.getMessage());
            return "LOCAL_HASH_" + Numeric.toHexString(hashBytes);
        }
    }
}
