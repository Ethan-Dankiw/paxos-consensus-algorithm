package net.ethandankiw.managers;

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

import net.ethandankiw.socket.ClientSocketUtils;

public class KeyManager {

	public static final Logger logger = LoggerFactory.getLogger(KeyManager.class);

	// Define the algorithm used for encryption
	private static final String KEY_ALGORITHM = "RSA";

	// Define the algorithm used for signing
	private static final String SIGNING_ALGORITHM = "SHA256with" + KEY_ALGORITHM;

	// Store the public and private key
	private static PublicKey publicKey;
	private static PrivateKey privateKey;

	// TODO: Store the public key that has been encrypted using the private key


	public KeyManager() {
	}

	/**
	 * Retrieve the generated public key that has been base64 encoded
	 * @return public key that has been base64 encoded (null if key does not exist, or cannot be encoded)
	 */
	public static @Nullable String getEncodedPublicKey() {
		// Get the public key
		PublicKey key = getPublicKey();

		// If the public key does not exist
		if (key == null) {
			logger.error("Unable to generate public key message to the server, as the public key has not be generated");
			logger.debug("Call `KeyManager.generateKeys()` to generated the public and private key");
			return null;
		}

		// Create a base64 encoder
		Base64.Encoder encoder = Base64.getEncoder();

		// Get the byte encoded public key
		byte[] bytes = key.getEncoded();

		// If the key does not support encoding
		if (bytes == null) {
			logger.error("Unable to encode the public key, as encoding is not supported");
			return null;
		}

		// Encode the string into base64
		String encoded = encoder.encodeToString(bytes);

		// If the base64 encoded key does not exist
		if (encoded == null) {
			logger.error("Base64 encoded public key cound not be generated");
			return null;
		}

		// Return the encoded string
		return encoded;
	}


	/**
	 * Generate the public and private keys
	 *
	 * @return boolean for if the keys were generated successfully
	 */
	public static boolean generateKeys() {
		try {
			// Create a key generator for RSA keys
			KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(KEY_ALGORITHM);

			// Initialise the generate to use 4096 bits for the keys
			keyPairGenerator.initialize(4096);

			// Generate the RSA public and private key
			KeyPair keyPair = keyPairGenerator.generateKeyPair();

			// Store the public and private key
			publicKey = keyPair.getPublic();
			privateKey = keyPair.getPrivate();

			// Log the success
			logger.debug("{} keys have been generated successfully", KEY_ALGORITHM);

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
		// Get the private key
		PrivateKey key = getPrivateKey();

		// If the private key has not been created
		if (key == null) {
			logger.error("Unable to sign data as the private key has not been generated");
			logger.debug("Call 'CryptoUtils.generateKeys()' to generate the keys");
			return null;
		}

		try {
			// Create a signer instance
			Signature signer = Signature.getInstance(SIGNING_ALGORITHM);

			// Initialise the signer with the private key
			signer.initSign(key);

			// Convert the input data to an array of bytes
			byte[] bytes = data.getBytes();

			// Store the data in the signer
			signer.update(bytes);

			// Sign the input data
			byte[] signature = signer.sign();

			// Get the base64 encoder
			Base64.Encoder encoder = Base64.getEncoder();

			// Encode the string into base64
			String encoded = encoder.encodeToString(signature);

			// Log the success
			logger.debug("Data has been signed successfully using {} private key", KEY_ALGORITHM);

			// Return the encoded string
			return encoded;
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


	/**
	 * Retrieve the generated public key
	 * @return public key (null if not generated)
	 */
	private static @Nullable PublicKey getPublicKey() {
		return publicKey;
	}

	/**
	 * Retrieve the generated private key
	 * @return private key (null if not generated)
	 */
	private static @Nullable PrivateKey getPrivateKey() {
		return privateKey;
	}
}
