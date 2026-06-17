package sp;

import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;

import core.Msg;
import exceptions.BadChecksumException;
import exceptions.IWProtocolException;
import exceptions.IllegalMsgException;

/*
 * Base message class of the Sensor Protocol.
 */
public class SPMsg extends Msg {
	protected static final String SP_HEADER = "sp ";

	protected String sender;
	protected String receiver;
	protected long crc;

	public String getSender() {
		return sender;
	}

	public void setSender(String sender) {
		this.sender = sender;
	}

	public String getReceiver() {
		return receiver;
	}

	public void setReceiver(String receiver) {
		this.receiver = receiver;
	}

	public long getCrc() {
		return crc;
	}

	public void setCrc(long crc) {
		this.crc = crc;
	}

	/*
	 * Concrete message classes override this method to create themselves from
	 * their typed fields. The base class can only hold an already created message.
	 */
	public void create() {
		if (this.data == null) {
			throw new IllegalArgumentException("Cannot create a generic SP message");
		}
	}

	/*
	 * Prepend SP header to a message body.
	 */
	@Override
	public void create(String data) {
		String sentence = SP_HEADER + data.trim();
		this.data = sentence;
		this.dataBytes = sentence.getBytes(StandardCharsets.UTF_8);
	}

	/*
	 * Check the SP header, select the concrete message type and delegate parsing.
	 * KI-Unterstuetzung wurde genutzt, um diese Trennung mit dem SLP-Beispiel zu vergleichen.
	 */
	@Override
	public Msg parse(String sentence) throws IWProtocolException {
		if (sentence == null || !sentence.startsWith(SP_HEADER)) {
			throw new IllegalMsgException();
		}

		String data = sentence.substring(SP_HEADER.length()).trim();
		if (data.isEmpty()) {
			throw new IllegalMsgException();
		}

		String[] parts = data.split("\\s+", 2);
		SPMsg pdu;
		if (SPMeasurementMsg.SP_MEASUREMENT_HEADER.equals(parts[0])) {
			pdu = new SPMeasurementMsg();
		} else if (SPAckMsg.SP_ACK_HEADER.equals(parts[0])) {
			pdu = new SPAckMsg();
		} else {
			throw new IllegalMsgException();
		}

		pdu.setConfiguration(this.config);
		return pdu.parse(data);
	}

	protected static long calculateCrc(String data) {
		// Die CRC32-Nutzung wurde mit KI-Unterstuetzung geprueft und an dieses String-Format angepasst.
		CRC32 crc32 = new CRC32();
		crc32.update(data.getBytes(StandardCharsets.UTF_8));
		return crc32.getValue();
	}

	protected void validateCrc(String data) throws BadChecksumException {
		long expected = calculateCrc(data);
		if (expected != this.crc) {
			throw new BadChecksumException(expected, this.crc);
		}
	}

	protected static void requireToken(String token) {
		if (token == null || token.isBlank()) {
			throw new IllegalArgumentException("Sensor protocol fields must not be empty");
		}
	}

	@Override
	public String toString() {
		if (this.data != null) {
			return this.data;
		}
		if (this.dataBytes != null) {
			return new String(this.dataBytes, StandardCharsets.UTF_8);
		}
		return "";
	}
}
