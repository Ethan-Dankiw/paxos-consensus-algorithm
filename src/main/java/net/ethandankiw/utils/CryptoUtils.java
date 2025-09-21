package net.ethandankiw.utils;

import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.util.Base64;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CryptoUtils {

	public static final Logger logger = LoggerFactory.getLogger(CryptoUtils.class);

	// Define the algorithm used for encryption
	private static final String ENCRYPTION_ALGORITHM = "RSA";

	// Define the algorithm used for signing
	private static final String SIGNING_ALGORITHM = "SHA256with" + ENCRYPTION_ALGORITHM;

	// Store the public and private key
	private static PublicKey publicKey;
	private static PrivateKey privateKey;

	// TODO: Store the public key that has been encrypted using the private key


	private CryptoUtils() {
	}


	/**
	 * Generate the public and private keys
	 *
	 * @return boolean for if the keys were generated successfully
	 */
	public static boolean generateKeys() {
		try {
			// Create a key generator for RSA keys
			KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(ENCRYPTION_ALGORITHM);

			// Initialise the generate to use 4096 bits for the keys
			keyPairGenerator.initialize(4096);

			// Generate the RSA public and private key
			KeyPair keyPair = keyPairGenerator.generateKeyPair();

			// Store the public and private key
			publicKey = keyPair.getPublic();
			privateKey = keyPair.getPrivate();

			// Return that the keys were generated successfully
			return true;
		} catch (NoSuchAlgorithmException nsae) {
			logger.error("Unable to generate RSA key pair as algorithm is invalid: {}", nsae.getMessage());
			return false;
		}
	}


	/**
	 * Sign some data using the private key
	 *
	 * @return signed signature as a string
	 */
	public static @Nullable String sign(@NotNull String data) {
		// If the private key has not been created
		if (privateKey == null) {
			logger.error("Unable to sign data as the private key has not been generated");
			logger.debug("Call 'CryptoUtils.generateKeys()' to generate the keys");
			return null;
		}

		try {
			// Create a signer instance
			Signature signer = Signature.getInstance(SIGNING_ALGORITHM);

			// Initialise the signer with the private key
			signer.initSign(privateKey);

			// Convert the input data to an array of bytes
			byte[] bytes = data.getBytes();

			// Store the data in the signer
			signer.update(bytes);

			// Sign the input data
			byte[] signature = signer.sign();

			// Get the base64 encoded
			Base64.Encoder encoder = Base64.getEncoder();

			// Convert the signature into a base64 encoded string
			return encoder.encodeToString(signature);
		} catch (NoSuchAlgorithmException nsae) {
			logger.error("Unable to sign data as algorithm is invalid: {}", nsae.getMessage());
			return null;
		} catch (InvalidKeyException ike) {
			logger.error("Unable to sign data as key is invalid: {}", ike.getMessage());
			return null;
		} catch (SignatureException se) {
			logger.error("Unable to sign data as input data is invalid or signer has not been initialised: {}", se.getMessage());
			return null;
		}
	}

}
