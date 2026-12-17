// Code 7.6: moc vao vong doi cua UNG DUNG web. Khi Tomcat go ung dung (undeploy,
// tat may chu), contextDestroyed duoc goi: tat be worker de khong con luong mo coi.
// Mot luong nen dinh ky don cac viec da xong qua 10 phut.
package controller;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import model.BO.ProccessingBOSua;

//@vdA
@WebListener
public class VongDoiWorker implements ServletContextListener {
	private ScheduledExecutorService donDep;

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		donDep = Executors.newSingleThreadScheduledExecutor();
		donDep.scheduleAtFixedRate(() -> ProccessingBOSua.donDep(10 * 60_000L),
				1, 1, TimeUnit.MINUTES);
	}

	@Override
	public void contextDestroyed(ServletContextEvent sce) {
		donDep.shutdownNow();
		try {
			ProccessingBOSua.tat();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
//@vdB
