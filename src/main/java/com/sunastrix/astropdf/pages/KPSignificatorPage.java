package com.sunastrix.astropdf.pages;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import com.sunastrix.astroganitlib.horo.DesktopHoroNew;
import com.sunastrix.astropdf.calculation.KPPlanetSignificationView2Calculation;
import com.sunastrix.astropdf.calculation.KpKundliCalculation;
import com.sunastrix.astropdf.model.HouseSignificatorsBean;
import com.sunastrix.astropdf.model.PageInfo;
import com.sunastrix.astropdf.model.PlanetSignificationBean;
import com.sunastrix.astropdf.model.PlanetSignificationView2Bean;
import com.sunastrix.astropdf.util.Constant;

public class KPSignificatorPage extends BasePage {
	/*
	 * Color[] planetColors = { new Color(230, 30, 70), new Color(200, 30, 160), new
	 * Color(230, 110, 0), new Color(0, 90, 210), new Color(220, 30, 30), new
	 * Color(0, 150, 150), new Color(210, 130, 0), new Color(50, 60, 200), new
	 * Color(0, 135, 60), new Color(140, 40, 190), new Color(180, 80, 0), new
	 * Color(0, 130, 190), new Color(200, 40, 90) };
	 */

	public KPSignificatorPage(DesktopHoroNew desktopHoro, Constant constant, String langCode) {
		this.desktopHoro = desktopHoro;
		this.constant = constant;
		if (!langCode.equals("0")) {
			headingFontSize = 18f;
			subHeadingFontSize = 12f;
			tableHeadingFontSize = 13f;
			tableContentFontSize = 12f;

		}
	}

	public PageInfo drawPage(PDDocument document, PDType0Font poppinsRegularFont, PDType0Font krutiDevRegularFont) {
		String pageHeading = constant.getPlanetAndHouseSignificators();
		this.document = document;
		this.poppinsRegularFont = poppinsRegularFont;
		this.krutiDevRegularFont = krutiDevRegularFont;
		PageDetail pageDetail = addPage(pageHeading);

		try (PDPageContentStream cs = new PDPageContentStream(document, pageDetail.getPage())) {

			this.contentStream = cs;
			drawShape.initialize(pageHeight, pageWidth, document, cs);
			drawColorShape.initialize(pageHeight, pageWidth, document, cs);
			drawPageBorder(document, pageDetail.getPage());
			drawCornerImages();
			drawHeader1(pageWidth, pageHeight, krutiDevRegularFont, pageHeading, headingFontSize);
			// Draw Basic Details
			float tableX = 39f;
			float tableY = 680f;
			float tableWidth = 514f;
			float tableHeight = 26 + 12 * 23 + 5 * 1;

			float bgX = tableX - 10f;
			float bgY = tableY - tableHeight + 26 - 15f;
			float bgWidth = tableWidth + 19f;
			float bgHeight = tableHeight + 37f;

			float headWidth = 170f;
			float headHeight = 26f;
			float headMargin = 13.2f;
			drawBgWithHeader(bgX, bgY, bgWidth, bgHeight, headWidth, headHeight, headMargin,
					constant.getHouseSignificators(), (int) subHeadingFontSize);
			drawBhavSignificatorTable(tableX, tableY, tableWidth);
			tableX = 39f;
			tableY = 305f;
			tableWidth = 514f;
			tableHeight = 26 + 9 * 23 + 5 * 1;

			bgX = tableX - 10f;
			bgY = tableY - tableHeight + 26 - 15f;
			bgWidth = tableWidth + 19f;
			bgHeight = tableHeight + 37f;

			headWidth = 170f;
			headHeight = 26f;
			headMargin = 13.2f;
			drawBgWithHeader(bgX, bgY, bgWidth, bgHeight, headWidth, headHeight, headMargin,
					constant.getPlanetSignificatorsView2(), (int) subHeadingFontSize);
			drawPlanetSignificatorView2Table(tableX, tableY, tableWidth);
			drawFooter(poppinsRegularFont, poppinsRegularFont, 15);
		} catch (Exception e) {
			// TODO: handle exception
		}
		return pageDetail.getPageInfo();
	}

	private void drawBhavSignificatorTable(float x, float y, float width) throws IOException {
		float tx = x;
		float ty = y;
		float headerHeight = 26f;
		float rowHeight = 23f;
		float radius = 8;
		int rowCount = 12;
		float divider = 1f;
		Color gradientEnd = new Color(255, 174, 35);
		Color gradientStart = new Color(235, 78, 0);
		Color headerBorderColor = new Color(205, 50, 0);
		Color outerBorderColor = new Color(215, 125, 40);
		Color gridColor = new Color(225, 215, 200);
		Color alternateRowColor = new Color(255, 250, 240);
		Color rowColor;

		drawColorShape.drawTopRoundedGradientRect(tx, ty, width, headerHeight, radius - 2, gradientStart, gradientEnd,
				false);
		ty -= .5;
		drawColorShape.drawLine(tx, ty, tx + width, ty, 1f, gridColor);

		for (int i = 0; i < rowCount; i++) {
			ty = ty - rowHeight - .5f;
			if (i % 2 == 0) {
				rowColor = Color.WHITE;
			} else {
				rowColor = new Color(251, 241, 225);
			}
			contentStream.setNonStrokingColor(rowColor);
			if (i == rowCount - 1) {
				drawColorShape.drawSolidBottomRoundedRectangle(tx, ty, width, rowHeight, radius, rowColor);
			} else {
				drawColorShape.drawSolidRectAngle(tx, ty, width, rowHeight, rowColor);
				ty -= .5;
				drawColorShape.drawLine(tx, ty, tx + width, ty, 1, gridColor);
			}
		}

		System.out.println("Width--" + width);
		// float[] columnWidth = { 90f, 90f, 150f, 110f };
		float[] columnWidth = { 160f };
		float cx = x;
		float tableHeight = headerHeight + rowCount * rowHeight + rowCount * divider;
		for (int i = 0; i < columnWidth.length; i++) {
			cx += columnWidth[i];
			System.out.println(cx);
			drawColorShape.drawLine(cx, ty, cx, ty + tableHeight, 1f, gridColor);
		}
		contentStream.saveGraphicsState();
		contentStream.setStrokingColor(outerBorderColor);
		contentStream.setLineWidth(1f);
		drawColorShape.drawRoundedRectangle(tx, ty, width, tableHeight, radius);
		contentStream.stroke();
		contentStream.restoreGraphicsState();
		populateBhavSigniFicatorTable(x, y, width);
	}

	void populateBhavSigniFicatorTable(float x, float y, float width) throws IOException {
		String[] heading = constant.getBhavSignificatorHeading();
		ArrayList<HouseSignificatorsBean> list = new KpKundliCalculation(desktopHoro, constant)
				.getKPHouseSignificatorsData();
		float headerHeight = 26f;
		float tx = x;
		float rowHeight = 23f;
		float starty = utility.getTextBaseline(krutiDevRegularFont, y, headerHeight, tableHeadingFontSize);
		float[] columnWidth = { 160f };
		for (int i = 0; i < heading.length; i++) {
			drawColorShape.drawBoldText(tx + 20f, starty, heading[i], krutiDevRegularFont, tableHeadingFontSize,
					Color.WHITE);
			if (i < heading.length) {
				tx += columnWidth[0];
			}
		}
		starty = y - rowHeight - 1;
		starty = utility.getTextBaseline(krutiDevRegularFont, starty, rowHeight, tableContentFontSize);

		HouseSignificatorsBean houseSignificatorsBean;
		for (int i = 0; i < list.size(); i++) {
			houseSignificatorsBean = list.get(i);
			tx = x;
			/*
			 * drawColorShape.drawText(tx + 20, starty,
			 * String.valueOf(houseSignificatorsBean.getHouseNo()), krutiDevRegularFont,
			 * tableContentFontSize, planetColors[i]);
			 */
			drawColorShape.drawBoldText(tx + 20, starty, String.valueOf(houseSignificatorsBean.getHouseNo()),
					krutiDevRegularFont, tableContentFontSize, planetColors[i]);
			tx += columnWidth[0];
			/*
			 * drawColorShape.drawText(tx + 20, starty,
			 * houseSignificatorsBean.getSignificator(), krutiDevRegularFont,
			 * tableContentFontSize, planetColors[i]);
			 */
			drawColorShape.drawBoldText(tx + 20, starty, houseSignificatorsBean.getSignificator(), krutiDevRegularFont,
					tableContentFontSize, planetColors[i]);

			starty -= rowHeight + 1;
		}
	}

	private void drawPlanetSignificatorView2Table(float x, float y, float width) throws IOException {
		float tx = x;
		float ty = y;
		float headerHeight = 26f;
		float rowHeight = 23f;
		float radius = 8;
		int rowCount = 9;
		float divider = 1f;
		Color gradientEnd = new Color(255, 174, 35);
		Color gradientStart = new Color(235, 78, 0);
		Color headerBorderColor = new Color(205, 50, 0);
		Color outerBorderColor = new Color(215, 125, 40);
		Color gridColor = new Color(225, 215, 200);
		Color alternateRowColor = new Color(255, 250, 240);
		Color rowColor;

		drawColorShape.drawTopRoundedGradientRect(tx, ty, width, headerHeight, radius - 2, gradientStart, gradientEnd,
				false);
		ty -= .5;
		drawColorShape.drawLine(tx, ty, tx + width, ty, 1f, gridColor);

		for (int i = 0; i < rowCount; i++) {
			ty = ty - rowHeight - .5f;
			if (i % 2 == 0) {
				rowColor = Color.WHITE;
			} else {
				rowColor = new Color(251, 241, 225);
			}
			contentStream.setNonStrokingColor(rowColor);
			if (i == rowCount - 1) {
				drawColorShape.drawSolidBottomRoundedRectangle(tx, ty, width, rowHeight, radius, rowColor);
			} else {
				drawColorShape.drawSolidRectAngle(tx, ty, width, rowHeight, rowColor);
				ty -= .5;
				drawColorShape.drawLine(tx, ty, tx + width, ty, 1, gridColor);
			}
		}

		System.out.println("Width--" + width);
		float firstColumnWidth = 60f;
		float columnWidth = (width - firstColumnWidth) / 4;
		float cx = x + firstColumnWidth;
		float tableHeight = headerHeight + rowCount * rowHeight + rowCount * divider;
		for (int i = 0; i < 4; i++) {
			drawColorShape.drawLine(cx, ty, cx, ty + tableHeight, 1f, gridColor);
			cx += columnWidth;
		}
		contentStream.saveGraphicsState();
		contentStream.setStrokingColor(outerBorderColor);
		contentStream.setLineWidth(1f);
		drawColorShape.drawRoundedRectangle(tx, ty, width, tableHeight, radius);
		contentStream.stroke();
		contentStream.restoreGraphicsState();
		populatePlanetSignifiactionView2Table(x, y, width);
	}

	void populatePlanetSignifiactionView2Table(float x, float y, float width) throws IOException {
		String[] heading = constant.getPlanetSignificator2Heading();
		ArrayList<PlanetSignificationView2Bean> list = new KPPlanetSignificationView2Calculation(desktopHoro)
				.getPlanetSignifiactionView2Data();
		float headerHeight = 26f;

		float rowHeight = 23f;
		float starty = utility.getTextBaseline(krutiDevRegularFont, y, headerHeight, tableHeadingFontSize);
		float firstColumnWidth = 60f;
		float columnWidth = (width - firstColumnWidth) / 4;
		float tx = x;
		for (int i = 0; i < heading.length; i++) {
			/*
			 * drawColorShape.drawBoldText(tx + 20f, starty, heading[i],
			 * krutiDevRegularFont, tableHeadingFontSize, Color.WHITE);
			 */
			drawColorShape.drawCenteredBoldText(tx, firstColumnWidth, starty, heading[i], (int) tableHeadingFontSize,
					krutiDevRegularFont, Color.WHITE);

			tx += firstColumnWidth;
			firstColumnWidth = columnWidth;

		}
		starty = y - rowHeight - 1;
		starty = utility.getTextBaseline(krutiDevRegularFont, starty, rowHeight, tableContentFontSize);
		firstColumnWidth = 60f;
		PlanetSignificationView2Bean planetSignificationView2Bean;
		for (int i = 0; i < list.size(); i++) {
			planetSignificationView2Bean = list.get(i);
			tx = x;

			/*
			 * drawColorShape.drawText(tx+60 , starty,
			 * planetSignificationView2Bean.getPlaNo(), krutiDevRegularFont,
			 * tableHeadingFontSize, planetColors[i]);
			 */

			/*
			 * drawColorShape.drawCenteredText(planetSignificationView2Bean.getPlaNo(), tx,
			 * tx + firstColumnWidth, starty, krutiDevRegularFont, tableHeadingFontSize,
			 * planetColors[i]);
			 */
			drawColorShape.drawCenteredBoldText(tx, firstColumnWidth, starty, planetSignificationView2Bean.getPlaNo(),
					(int) tableContentFontSize, krutiDevRegularFont, planetColors[i]);

			tx += firstColumnWidth;
			/*
			 * drawColorShape.drawText(tx + 20, starty,
			 * planetSignificationView2Bean.getL1(), poppinsRegularFont,
			 * tableContentFontSize, planetColors[i]);
			 */
			/*
			 * drawColorShape.drawCenteredText(planetSignificationView2Bean.getL1(), tx, tx
			 * + columnWidth, starty, krutiDevRegularFont, tableContentFontSize,
			 * planetColors[i]);
			 */

			drawColorShape.drawCenteredBoldText(tx, columnWidth, starty, planetSignificationView2Bean.getL1(),
					(int) tableContentFontSize, krutiDevRegularFont, planetColors[i]);
			tx += columnWidth;
			/*
			 * drawColorShape.drawText(tx + 20, starty,
			 * planetSignificationView2Bean.getL2(), poppinsRegularFont,
			 * tableContentFontSize, planetColors[i]);
			 */
			/*
			 * drawColorShape.drawCenteredText(planetSignificationView2Bean.getL2(), tx, tx
			 * + columnWidth, starty, krutiDevRegularFont, tableContentFontSize,
			 * planetColors[i]);
			 */
			drawColorShape.drawCenteredBoldText(tx, columnWidth, starty, planetSignificationView2Bean.getL2(),
					(int) tableContentFontSize, krutiDevRegularFont, planetColors[i]);
			tx += columnWidth;
			/*
			 * drawColorShape.drawText(tx + 20, starty,
			 * planetSignificationView2Bean.getL3(), poppinsRegularFont,
			 * tableContentFontSize, planetColors[i]);
			 */
			/*
			 * drawColorShape.drawCenteredText(planetSignificationView2Bean.getL3(), tx, tx
			 * + columnWidth, starty, krutiDevRegularFont, tableContentFontSize,
			 * planetColors[i]);
			 */
			drawColorShape.drawCenteredBoldText(tx, columnWidth, starty, planetSignificationView2Bean.getL3(),
					(int) tableContentFontSize, krutiDevRegularFont, planetColors[i]);
			tx += columnWidth;
			/*
			 * drawColorShape.drawText(tx + 20, starty,
			 * planetSignificationView2Bean.getL4(), poppinsRegularFont,
			 * tableContentFontSize, planetColors[i]);
			 */
			/*
			 * drawColorShape.drawCenteredText(planetSignificationView2Bean.getL4(), tx, tx
			 * + columnWidth, starty, krutiDevRegularFont, tableContentFontSize,
			 * planetColors[i]);
			 */
			drawColorShape.drawCenteredBoldText(tx, columnWidth, starty, planetSignificationView2Bean.getL4(),
					(int) tableContentFontSize, krutiDevRegularFont, planetColors[i]);

			starty -= rowHeight + 1;

		}
	}
}
