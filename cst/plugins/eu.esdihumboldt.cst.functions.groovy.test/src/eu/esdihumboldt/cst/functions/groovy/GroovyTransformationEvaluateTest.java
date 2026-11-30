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
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import javax.xml.namespace.QName;

import org.junit.Test;

import eu.esdihumboldt.cst.functions.groovy.internal.InstanceAccessorArrayList;
import eu.esdihumboldt.hale.common.core.report.SimpleLog;
import eu.esdihumboldt.hale.common.instance.groovy.InstanceBuilder;
import eu.esdihumboldt.hale.common.instance.model.Instance;
import eu.esdihumboldt.hale.common.instance.model.impl.DefaultInstance;
import eu.esdihumboldt.hale.common.schema.model.TypeDefinition;
import eu.esdihumboldt.hale.common.schema.model.constraint.type.Binding;
import eu.esdihumboldt.hale.common.schema.model.constraint.type.HasValueFlag;
import eu.esdihumboldt.hale.common.schema.model.impl.DefaultPropertyDefinition;
import eu.esdihumboldt.hale.common.schema.model.impl.DefaultTypeDefinition;
import eu.esdihumboldt.util.groovy.sandbox.DefaultGroovyService;
import eu.esdihumboldt.util.groovy.sandbox.GroovyService;
import groovy.lang.Script;

/**
 * Runs scripts through {@link GroovyTransformation#evaluate} to check how the
 * script result is used as value of the target instance.
 *
 * ING-5512
 */
public class GroovyTransformationEvaluateTest {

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

	private static TypeDefinition targetType() {
		DefaultTypeDefinition stringType = new DefaultTypeDefinition(new QName("string"));
		stringType.setConstraint(HasValueFlag.ENABLED);
		stringType.setConstraint(Binding.get(String.class));

		DefaultTypeDefinition target = new DefaultTypeDefinition(new QName("Target"));
		new DefaultPropertyDefinition(new QName("name"), target, stringType);
		return target;
	}

	private Instance run(String scriptText) throws Exception {
		GroovyService service = new DefaultGroovyService();
		service.setRestrictionActive(false);

		InstanceAccessorArrayList<Object> sources = new InstanceAccessorArrayList<>();
		sources.add(new DefaultInstance(null, null));
		sources.add(new DefaultInstance(null, null));

		groovy.lang.Binding binding = new groovy.lang.Binding();
		binding.setVariable("sources", sources);
		Script script = service.parseScript(scriptText, binding);

		return (Instance) GroovyTransformation.evaluate(script, new InstanceBuilder(false),
				targetType(), service, log);
	}

	@Test
	public void sourceInstancesFromEachAreNotUsedAsValue() throws Exception {
		Instance result = run("_target = { name('test') }\nsources.each { }");

		assertEquals("test", result.getProperty(new QName("name"))[0]);
		assertNull(result.getValue());
		assertEquals(1, warnings.size());
	}

	@Test
	public void simpleScriptResultIsUsedAsValue() throws Exception {
		Instance result = run("_target = { name('test') }\n'value'");

		assertEquals("value", result.getValue());
		assertTrue(warnings.isEmpty());
	}

}
