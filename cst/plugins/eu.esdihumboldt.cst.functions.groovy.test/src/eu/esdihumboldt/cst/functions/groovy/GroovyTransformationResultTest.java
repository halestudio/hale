/*
 * Copyright (c) 2026 wetransform GmbH
 *
 * All rights reserved. This program and the accompanying materials are made
 * available under the terms of the GNU Lesser General Public License as
 * published by the Free Software Foundation, either version 3 of the License,
 * or (at your option) any later version.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this distribution. If not, see <http://www.gnu.org/licenses/>.
 */
package eu.esdihumboldt.cst.functions.groovy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import eu.esdihumboldt.cst.functions.groovy.internal.InstanceAccessorArrayList;
import eu.esdihumboldt.hale.common.core.report.SimpleLog;
import eu.esdihumboldt.hale.common.instance.groovy.InstanceAccessor;
import eu.esdihumboldt.hale.common.instance.model.MutableInstance;
import eu.esdihumboldt.hale.common.instance.model.impl.DefaultInstance;

/**
 * Tests for using the script result as value of the target instance.
 *
 * ING-5512
 */
public class GroovyTransformationResultTest {

	private final List<String> warnings = new ArrayList<>();

	private final SimpleLog log = new SimpleLog() {

		@Override
		public void warn(String message, Throwable e) {
			warnings.add(message);
		}

		@Override
		public void error(String message, Throwable e) {
		}

		@Override
		public void info(String message, Throwable e) {
		}
	};

	@Test
	public void simpleScriptResultIsUsedAsValue() {
		MutableInstance target = new DefaultInstance(null, null);

		GroovyTransformation.useScriptResultAsValue(target, "value", log);

		assertEquals("value", target.getValue());
		assertEquals(0, warnings.size());
	}

	@Test
	public void existingValueIsNotOverridden() {
		MutableInstance target = new DefaultInstance(null, null);
		target.setValue("existing");

		GroovyTransformation.useScriptResultAsValue(target, "value", log);

		assertEquals("existing", target.getValue());
	}

	@Test
	public void sourceInstancesFromEachAreNotUsedAsValue() {
		// result of `refGebaeudequerschnitt.each { ... }` as last statement
		InstanceAccessorArrayList<Object> sources = new InstanceAccessorArrayList<>();
		sources.add(new DefaultInstance(null, null));
		sources.add(new DefaultInstance(null, null));
		MutableInstance target = new DefaultInstance(null, null);

		GroovyTransformation.useScriptResultAsValue(target, sources, log);

		assertNull(target.getValue());
		assertEquals(1, warnings.size());
	}

	@Test
	public void accessorIsNotUsedAsValue() {
		// result of `refGebaeudequerschnitt.p.each { ... }` as last statement
		InstanceAccessor accessor = new InstanceAccessor(
				Arrays.asList(new DefaultInstance(null, null)));
		MutableInstance target = new DefaultInstance(null, null);

		GroovyTransformation.useScriptResultAsValue(target, accessor, log);

		assertNull(target.getValue());
		assertEquals(1, warnings.size());
	}

	@Test
	public void listOfSimpleValuesIsUsedAsValue() {
		List<String> values = Arrays.asList("a", "b");
		MutableInstance target = new DefaultInstance(null, null);

		GroovyTransformation.useScriptResultAsValue(target, values, log);

		assertEquals(values, target.getValue());
		assertEquals(0, warnings.size());
	}

	@Test
	public void arrayOfInstancesIsNotUsedAsValue() {
		// e.g. the result of group.getProperty(...)
		Object[] sources = new Object[] { new DefaultInstance(null, null) };
		MutableInstance target = new DefaultInstance(null, null);

		GroovyTransformation.useScriptResultAsValue(target, sources, log);

		assertNull(target.getValue());
		assertEquals(1, warnings.size());
	}

	@Test
	public void arrayOfSimpleValuesIsUsedAsValue() {
		Object[] values = new Object[] { "a", "b" };
		MutableInstance target = new DefaultInstance(null, null);

		GroovyTransformation.useScriptResultAsValue(target, values, log);

		assertEquals(values, target.getValue());
		assertEquals(0, warnings.size());
	}

	@Test
	public void selfReferencingListIsChecked() {
		List<Object> values = new ArrayList<>();
		values.add(values);
		values.add(new DefaultInstance(null, null));
		MutableInstance target = new DefaultInstance(null, null);

		GroovyTransformation.useScriptResultAsValue(target, values, log);

		assertNull(target.getValue());
		assertEquals(1, warnings.size());
	}

	@Test
	public void selfReferencingArrayIsUsedAsValue() {
		Object[] values = new Object[2];
		values[0] = values;
		values[1] = "a";
		MutableInstance target = new DefaultInstance(null, null);

		GroovyTransformation.useScriptResultAsValue(target, values, log);

		assertEquals(values, target.getValue());
		assertEquals(0, warnings.size());
	}

}
