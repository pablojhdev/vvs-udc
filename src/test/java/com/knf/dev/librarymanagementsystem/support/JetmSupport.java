package com.knf.dev.librarymanagementsystem.support;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;

import etm.core.aggregation.Aggregate;
import etm.core.configuration.BasicEtmConfigurator;
import etm.core.configuration.EtmManager;
import etm.core.monitor.EtmMonitor;
import etm.core.renderer.MeasurementRenderer;

/**
 * Arranque de JETM compartido por las pruebas de rendimiento y comprobación de un techo.
 * La media de {@link Aggregate#getAverage()} está en milisegundos.
 */
public final class JetmSupport {

	/** Techo de una operación en memoria (mock), en milisegundos. */
	public static final double UNIDAD_MAX_MS = 500;

	/** Techo de una operación contra H2, en milisegundos. */
	public static final double INTEGRACION_MAX_MS = 2000;

	private JetmSupport() {
	}

	public static EtmMonitor monitor() {
		try {
			BasicEtmConfigurator.configure();
		} catch (IllegalStateException alreadyConfigured) {
			// otra prueba de la misma JVM ya configuró JETM
		}
		EtmMonitor monitor = EtmManager.getEtmMonitor();
		if (!monitor.isStarted()) {
			monitor.start();
		}
		return monitor;
	}

	public static void assertAverageBelow(EtmMonitor monitor, String pointName, double maxMilliseconds) {
		Map<String, Double> averages = new LinkedHashMap<>();
		monitor.render(new MeasurementRenderer() {
			@Override
			@SuppressWarnings("rawtypes")
			public void render(Map points) {
				for (Object value : points.values()) {
					collect((Aggregate) value, averages);
				}
			}
		});
		Double average = averages.get(pointName);
		assertTrue(average != null && average < maxMilliseconds,
				pointName + " debe quedar por debajo de " + maxMilliseconds + " ms y midió " + average);
	}

	@SuppressWarnings("rawtypes")
	private static void collect(Aggregate aggregate, Map<String, Double> averages) {
		averages.put(aggregate.getName(), aggregate.getAverage());
		Map children = aggregate.getChilds();
		if (children == null) {
			return;
		}
		for (Object child : children.values()) {
			collect((Aggregate) child, averages);
		}
	}
}
