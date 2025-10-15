package net.ethandankiw.core.crypto;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.utils.Base64Utils;

public class KeyManager {

	public static final Logger logger = LoggerFactory.getLogger(KeyManager.class);

	// Define the size of the RSA keys
	private static final int KEY_SIZE = 4096;

	// Define the block size for encryption
	private static final int BLOCK_SIZE = KEY_SIZE / 8 - 11;

	// Define the algorithm used for encryption
	private static final String KEY_ALGORITHM = "RSA";

	// Define the algorithm used for encryption/decryption
	private static final String CIPHER_ALGORITHM = "RSA/ECB/PKCS1Padding";

	// Define the algorithm used for signing
	private static final String SIGNING_ALGORITHM = "SHA256with" + KEY_ALGORITHM;

	// Store the public and private key
	private static PublicKey publicKey;
	private static PrivateKey privateKey;


	private KeyManager() {
	}


	/**
	 * Retrieve the generated public key that has been base64 encoded
	 *
	 * @return public key that has been base64 encoded (null if publicKey does not exist, or cannot be encoded)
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

		// If the publicKey does not support encoding
		if (bytes == null) {
			logger.error("Unable to encode the public key, as encoding is not supported");
			return null;
		}

		// Encode the string into base64
		String encoded = encoder.encodeToString(bytes);

		// If the base64 encoded publicKey does not exist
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
			// Create a publicKey generator for RSA keys
			KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(KEY_ALGORITHM);

			// Initialise the generate to use 4096 bits for the keys
			keyPairGenerator.initialize(KEY_SIZE);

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
			logger.error("Unable to generate RSA publicKey pair as algorithm is invalid: {}", nsae.getMessage());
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

			// Base64 encode the string
			String encoded = Base64Utils.encodeToString(signature);

			// If the encoded string does not exist
			if (encoded == null) {
				logger.error("Unable to sign the data as the signature could not be Base64 encoded");
				return null;
			}

			// Log the success
			logger.trace("Data has been signed successfully using {} private key", KEY_ALGORITHM);

			// Return the encoded string
			return encoded;
		} catch (NoSuchAlgorithmException nsae) {
			logger.error("Unable to sign data as algorithm is invalid: {}", nsae.getMessage());
			return null;
		} catch (InvalidKeyException ike) {
			logger.error("Unable to sign data as publicKey is invalid: {}", ike.getMessage());
			return null;
		} catch (SignatureException se) {
			logger.error("Unable to sign data as input data is invalid or signer has not been initialised: {}", se.getMessage());
			return null;
		}
	}


	/**
	 * Encrypt some data using a public key to be sent over the network
	 *
	 * @param keyString public key of the sender
	 * @param data data to encrypt
	 * @return encrypted data
	 */
	public static @Nullable String encrypt(@NotNull String keyString, @NotNull String data) {
		// Convert the base64 publicKey string into a public key
		PublicKey key = parsePublicKeyString(keyString);

		// If the publicKey does not exist
		if (key == null) {
			logger.error("Unable to encrypt data as public key does not exist");
			return null;
		}

		// Convert the data to a byte array
		byte[] bytes = data.getBytes();

		try {
			// Use a cipher to encrypt the data using the public key
			Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);

			// Initialise the cipher to encrypt with the public key
			cipher.init(Cipher.ENCRYPT_MODE, key);

			// Define the offset for reading the data
			int offset = 0;

			// Create a string builder for the encrypted data
			StringBuilder encryptedData = new StringBuilder();

			// While there is still data to encrypt
			while (offset < bytes.length) {
				// Define the chunk size
				int chunkSize = Math.min(bytes.length - offset, BLOCK_SIZE);

				// Encrypt the chunk
				byte[] encryptedChunk = cipher.doFinal(bytes, offset, chunkSize);

				// Base64 encode the encrypted chunk
				String encodedChunk = Base64Utils.encodeToString(encryptedChunk);

				// If the encoded chunk does not exist
				if (encodedChunk == null) {
					logger.error("Unable to encrypt the data as a chunk could not be Base64 encoded");
					return null;
				}

				// Append the encoded chunk to the encrypted data
				if (!encryptedData.isEmpty()) {
					encryptedData.append("|");
				}
				encryptedData.append(encodedChunk);

				// Update the offset
				offset += chunkSize;
			}

			// Return the encrypted data
			return encryptedData.toString();
		} catch (InvalidKeyException e) {
			logger.error("Unable to encrypt data as public key is invalid");
		} catch (NoSuchPaddingException e) {
			logger.error("Unable to encrypt data as padding transformation does not exist");
		} catch (NoSuchAlgorithmException e) {
			logger.error("Unable to encrypt data as algorithm is invalid");
		} catch (IllegalBlockSizeException e) {
			logger.error("Unable to encrypt data as block size is invalid");
		} catch (BadPaddingException e) {
			logger.error("Unable to encrypt data as padding is invalid");
		}

		return null;
	}


	/**
	 * Decrypt some data using the private key
	 *
	 * @param encryptedData encrypted data to decrypt
	 * @return decrypted data
	 */
	public static @Nullable String decrypt(@NotNull String encryptedData) {
		// Get the private key
		PrivateKey key = getPrivateKey();

		// If the private key does not exist
		if (key == null) {
			logger.error("Unable to decrypt data as private key does not exist");
			return null;
		}

		// Split the encrypted data into chunks
		String[] chunks = encryptedData.split("\\|");

		try {
			// Use a cipher to decrypt the data using the private key
			Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);

			// Initialise the cipher to decrypt with the private key
			cipher.init(Cipher.DECRYPT_MODE, key);

			// Create a string builder for the decrypted data
			StringBuilder decryptedData = new StringBuilder();

			// For each chunk
			for (String chunk : chunks) {
				// Decode the base64 encoded chunk
				byte[] decodedChunk = Base64Utils.decode(chunk);

				// If the decoded chunk does not exist
				if (decodedChunk == null) {
					logger.error("Unable to decrypt the data as a chunk could not be Base64 decoded");
					return null;
				}

				// Decrypt the chunk
				byte[] decryptedChunk = cipher.doFinal(decodedChunk);

				// Append the decrypted chunk to the decrypted data
				decryptedData.append(new String(decryptedChunk, StandardCharsets.UTF_8));
			}

			// Return the decrypted data
			return decryptedData.toString();
		} catch (NoSuchPaddingException e) {
			logger.error("Unable to decrypt data as padding transformation does not exist");
		} catch (IllegalBlockSizeException e) {
			logger.error("Unable to decrypt data as block size is invalid");
		} catch (NoSuchAlgorithmException e) {
			logger.error("Unable to decrypt data as algorithm is invalid");
		} catch (BadPaddingException e) {
			logger.error("Unable to decrypt data as padding is invalid");
		} catch (InvalidKeyException e) {
			logger.error("Unable to decrypt data as publicKey is invalid");
		}

		// Default to no decrypted data
	 	return null;
	}

	/**
	 * Verify that some data matches its signature
	 */
	public static boolean verify(@NotNull String data, @NotNull String encodedSignature, @NotNull String keyString) {
		// Convert the Base64 signature into a raw string
		byte[] signature = Base64Utils.decode(encodedSignature);

		// If the base64 encoded signature could not be decoded
		if (signature == null) {
			logger.error("Unable to verify data as Base64 signature could not be decoded");
			return false;
		}

		// Convert the public key string into a public key object
		PublicKey key = parsePublicKeyString(keyString);

		// If the public key could not be converted
		if (key == null) {
			logger.error("Unable to verify data as public key does not exist");
			return false;
		}

		try {
			// Create a signer instance
			Signature signer = Signature.getInstance(SIGNING_ALGORITHM);

			// Initialise the signer with the private key
			signer.initVerify(key);

			// Convert the input data to an array of bytes
			byte[] bytes = data.getBytes();

			// Store the data in the signer
			signer.update(bytes);

			// Verify the data using the signature and public key
			return signer.verify(signature);
		} catch (NoSuchAlgorithmException e) {
			logger.error("Unable to verify data signature as the publicKey algorithm does not exist");
		} catch (InvalidKeyException e) {
			logger.error("Unable to verify data signature as the public key is invalid");
		} catch (SignatureException e) {
			logger.error("Unable to verify data signature as the signature verifier failed");
		}

		// If any error, return failed verification
		return false;
	}


	/**
	 * Attempt to convert a Base64 encoded public key
	 *
	 * @param keyString Base64 encoded public key
	 * @return converted public key
	 */
	public static @Nullable PublicKey parsePublicKeyString(@NotNull String keyString) {
		// Decode the base64 string to raw character bytes
		byte[] bytes = Base64Utils.decode(keyString);

		// If there are no bytes
		if (bytes == null) {
			logger.error("Unable to convert Base64 publicKey into public key as the decoder returned no bytes");
			return null;
		}

		// Convert the bytes to an SPKI
		X509EncodedKeySpec keySpec = new X509EncodedKeySpec(bytes);

		try {
			// Get the publicKey factory for the RSA publicKey algorithm
			KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);

			// Generate the public key
			return keyFactory.generatePublic(keySpec);
		} catch (NoSuchAlgorithmException nsae) {
			logger.error("Unable to generate public key as algorithm does not exist");
			return null;
		} catch (InvalidKeySpecException e) {
			logger.error("Unable to generate public key as publicKey specification is invalid");
			return null;
		}
	}


	/**
	 * Retrieve the generated public key
	 *
	 * @return public key (null if not generated)
	 */
	private static @Nullable PublicKey getPublicKey() {
		return publicKey;
	}


	/**
	 * Retrieve the generated private key
	 *
	 * @return private key (null if not generated)
	 */
	private static @Nullable PrivateKey getPrivateKey() {
		return privateKey;
	}
}
