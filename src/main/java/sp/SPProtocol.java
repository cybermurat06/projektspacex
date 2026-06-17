package sp;

import java.io.IOException;

import core.Configuration;
import core.Msg;
import core.Protocol;
import exceptions.IWProtocolException;
import exceptions.IllegalMsgException;
import phy.PhyConfiguration;
import phy.PhyProtocol;

/*
 * Sensor Protocol implementation on top of PHY.
 */
public class SPProtocol implements Protocol {
	private final PhyProtocol phy;

	public SPProtocol(PhyProtocol proto) {
		this.phy = proto;
	}

	/*
	 * Compatibility with the Protocol interface. The string must already be a full
	 * Sensor Protocol sentence and is parsed by the message layer before sending.
	 */
	@Override
	public void send(String s, Configuration config) throws IOException, IWProtocolException {
		SPMsg parser = new SPMsg();
		send((SPMsg) parser.parse(s), config);
	}

	/*
	 * Send an SP message object. SPProtocol does not build protocol strings itself.
	 */
	public void send(SPMsg msg, Configuration config) throws IOException, IWProtocolException {
		if (msg.getData() == null) {
			msg.create();
		}
		this.phy.send(msg.toString(), config);
	}

	/*
	 * Receive via PHY, demultiplex SP data and delegate parsing to SPMsg.
	 */
	@Override
	public Msg receive() throws IOException, IWProtocolException {
		Msg in = this.phy.receive();

		if (!(in.getConfiguration() instanceof PhyConfiguration phyConfig)
				|| phyConfig.getPid() != proto_id.SP) {
			throw new IllegalMsgException();
		}

		SPMsg parser = new SPMsg();
		parser.setConfiguration(in.getConfiguration());
		SPMsg msg = (SPMsg) parser.parse(in.getData());
		msg.setConfiguration(in.getConfiguration());
		return msg;
	}
}
